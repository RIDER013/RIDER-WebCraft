import test from "node:test";
import assert from "node:assert/strict";
import { readFile } from "node:fs/promises";

const source = await readFile(new URL("./cloudflare-worker.js", import.meta.url), "utf8");
const workerModule = await import(`data:text/javascript;base64,${Buffer.from(source).toString("base64")}`);
const worker = workerModule.default;

function makeEnv(overrides = {}) {
  return {
    GITHUB_TOKEN: "test-token",
    GITHUB_OWNER: "RIDER013",
    GITHUB_REPO: "RIDER-WebCraft",
    GITHUB_BRANCH: "main",
    WORKFLOW_FILE: "build-customer-apk.yml",
    BUILD_LIMITER: { limit: async () => ({ success: true }) },
    ...overrides
  };
}

function makeRequest(path, { method = "GET", body, headers = {} } = {}) {
  return new Request(`https://worker.test${path}`, {
    method,
    headers,
    body: body === undefined ? undefined : JSON.stringify(body)
  });
}

test("health reports when server configuration is complete", async () => {
  const response = await worker.fetch(makeRequest("/health"), makeEnv());
  assert.equal(response.status, 200);
  assert.equal((await response.json()).buildConfigured, true);
});

test("build refuses requests when rate limiter is not configured", async () => {
  const response = await worker.fetch(
    makeRequest("/build", { method: "POST", body: {} }),
    makeEnv({ BUILD_LIMITER: undefined })
  );
  assert.equal(response.status, 503);
});

test("build rejects invalid Android package IDs before calling GitHub", async () => {
  const originalFetch = globalThis.fetch;
  globalThis.fetch = async () => {
    throw new Error("GitHub must not be called for invalid input");
  };
  try {
    const response = await worker.fetch(
      makeRequest("/build", {
        method: "POST",
        body: { appName: "Demo", packageId: "invalid", websiteUrl: "https://example.com" }
      }),
      makeEnv()
    );
    assert.equal(response.status, 400);
    assert.match((await response.json()).error, /package ID/i);
  } finally {
    globalThis.fetch = originalFetch;
  }
});

test("build dispatches validated inputs to the configured GitHub workflow", async () => {
  const originalFetch = globalThis.fetch;
  let capturedUrl = "";
  let capturedOptions;
  globalThis.fetch = async (url, options) => {
    capturedUrl = String(url);
    capturedOptions = options;
    return new Response(null, { status: 204 });
  };
  try {
    const response = await worker.fetch(
      makeRequest("/build", {
        method: "POST",
        headers: { "CF-Connecting-IP": "203.0.113.10" },
        body: {
          appName: "Demo App",
          packageId: "com.example.demo",
          websiteUrl: "https://example.com",
          pullToRefresh: true,
          nativeShare: true,
          iconPngB64: "cG5nLXRlc3Q=",
          splashImageB64: "anBnLXRlc3Q="
        }
      }),
      makeEnv()
    );
    const result = await response.json();
    assert.equal(response.status, 202);
    assert.equal(result.status, "queued");
    assert.ok(result.requestId);
    assert.match(capturedUrl, /actions\/workflows\/build-customer-apk\.yml\/dispatches$/);
    const dispatched = JSON.parse(capturedOptions.body);
    assert.equal(dispatched.ref, "main");
    assert.equal(dispatched.inputs.app_name, "Demo App");
    assert.equal(dispatched.inputs.package_id, "com.example.demo");
    assert.equal(dispatched.inputs.website_url, "https://example.com");
    assert.equal(dispatched.inputs.pull_to_refresh, "true");
    assert.equal(dispatched.inputs.native_share, "true");
    assert.equal(dispatched.inputs.icon_png_b64, "cG5nLXRlc3Q=");
    assert.equal(dispatched.inputs.splash_image_b64, "anBnLXRlc3Q=");
  } finally {
    globalThis.fetch = originalFetch;
  }
});

test("build rejects oversized custom launcher icon data before contacting GitHub", async () => {
  const originalFetch = globalThis.fetch;
  globalThis.fetch = async () => { throw new Error("GitHub must not be called for an oversized icon"); };
  try {
    const response = await worker.fetch(makeRequest("/build", { method: "POST", body: {
      appName: "Demo", packageId: "com.example.demo", websiteUrl: "https://example.com", iconPngB64: "x".repeat(60001)
    } }), makeEnv());
    assert.equal(response.status, 413);
    assert.match((await response.json()).error, /icon is too large/i);
  } finally { globalThis.fetch = originalFetch; }
});
test("build enforces the request content-length limit", async () => {
  const response = await worker.fetch(
    makeRequest("/build", {
      method: "POST",
      headers: { "Content-Length": "160001" },
      body: {}
    }),
    makeEnv()
  );
  assert.equal(response.status, 413);
});


test("build enforces the body limit even without a Content-Length header", async () => {
  const oversized = "x".repeat(160001);
  const request = new Request("https://worker.test/build", {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: oversized
  });
  assert.equal(request.headers.has("Content-Length"), false);
  const response = await worker.fetch(request, makeEnv());
  assert.equal(response.status, 413);
});

test("build returns a client error for malformed JSON", async () => {
  const request = new Request("https://worker.test/build", {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: "{not-json"
  });
  const response = await worker.fetch(request, makeEnv());
  assert.equal(response.status, 400);
  assert.match((await response.json()).error, /invalid json/i);
});

test("build rejects JSON arrays instead of treating them as request objects", async () => {
  const request = new Request("https://worker.test/build", {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: "[]"
  });
  const response = await worker.fetch(request, makeEnv());
  assert.equal(response.status, 400);
  assert.match((await response.json()).error, /json object/i);
});


test("build enforces the per-IP rate limit before contacting GitHub", async () => {
  const originalFetch = globalThis.fetch;
  globalThis.fetch = async () => {
    throw new Error("GitHub must not be called after a rate-limit rejection");
  };
  try {
    const response = await worker.fetch(
      makeRequest("/build", {
        method: "POST",
        headers: { "CF-Connecting-IP": "203.0.113.11" },
        body: { appName: "Demo", packageId: "com.example.demo", websiteUrl: "https://example.com" }
      }),
      makeEnv({ BUILD_LIMITER: { limit: async ({ key }) => ({ success: key !== "203.0.113.11" }) } })
    );
    assert.equal(response.status, 429);
  } finally {
    globalThis.fetch = originalFetch;
  }
});

test("build reports GitHub workflow dispatch failures without accepting the request", async () => {
  const originalFetch = globalThis.fetch;
  globalThis.fetch = async () => new Response("workflow dispatch denied", { status: 403 });
  try {
    const response = await worker.fetch(
      makeRequest("/build", {
        method: "POST",
        body: { appName: "Demo", packageId: "com.example.demo", websiteUrl: "https://example.com" }
      }),
      makeEnv()
    );
    assert.equal(response.status, 502);
    assert.match((await response.json()).details, /dispatch denied/);
  } finally {
    globalThis.fetch = originalFetch;
  }
});

test("status returns queued when the GitHub workflow has not appeared yet", async () => {
  const originalFetch = globalThis.fetch;
  globalThis.fetch = async () => Response.json({ workflow_runs: [] });
  try {
    const response = await worker.fetch(makeRequest("/status?id=req-queued"), makeEnv());
    assert.equal(response.status, 200);
    assert.deepEqual(await response.json(), { requestId: "req-queued", status: "queued" });
  } finally {
    globalThis.fetch = originalFetch;
  }
});

test("status exposes a download URL only when the matching APK artifact exists", async () => {
  const originalFetch = globalThis.fetch;
  let calls = 0;
  globalThis.fetch = async () => {
    calls += 1;
    if (calls === 1) {
      return Response.json({
        workflow_runs: [{
          id: 321,
          name: "Customer APK req-done",
          status: "completed",
          conclusion: "success",
          html_url: "https://github.com/RIDER013/RIDER-WebCraft/actions/runs/321"
        }]
      });
    }
    return Response.json({ artifacts: [{ id: 654, name: "customer-apk-req-done" }] });
  };
  try {
    const response = await worker.fetch(makeRequest("/status?id=req-done"), makeEnv());
    const result = await response.json();
    assert.equal(response.status, 200);
    assert.equal(result.status, "completed");
    assert.equal(result.downloadUrl, "https://worker.test/download?id=req-done");
    assert.equal(calls, 2);
  } finally {
    globalThis.fetch = originalFetch;
  }
});

test("download refuses a build that has not completed successfully", async () => {
  const originalFetch = globalThis.fetch;
  globalThis.fetch = async () => Response.json({
    workflow_runs: [{
      id: 987,
      name: "Customer APK req-running",
      status: "in_progress",
      conclusion: null
    }]
  });
  try {
    const response = await worker.fetch(makeRequest("/download?id=req-running"), makeEnv());
    assert.equal(response.status, 409);
  } finally {
    globalThis.fetch = originalFetch;
  }
});

test("download streams only the matching successful build artifact", async () => {
  const originalFetch = globalThis.fetch;
  const requested = [];
  globalThis.fetch = async (url) => {
    requested.push(String(url));
    if (requested.length === 1) {
      return Response.json({
        workflow_runs: [{
          id: 432,
          name: "Customer APK req-file",
          status: "completed",
          conclusion: "success"
        }]
      });
    }
    if (requested.length === 2) {
      return Response.json({
        artifacts: [
          { id: 999, name: "customer-apk-other-request" },
          { id: 777, name: "customer-apk-req-file" }
        ]
      });
    }
    return new Response(new Uint8Array([80, 75, 3, 4]), { status: 200 });
  };
  try {
    const response = await worker.fetch(makeRequest("/download?id=req-file"), makeEnv());
    assert.equal(response.status, 200);
    assert.equal(response.headers.get("Content-Type"), "application/zip");
    assert.match(response.headers.get("Content-Disposition"), /webcraft-req-file\.zip/);
    assert.deepEqual(Array.from(new Uint8Array(await response.arrayBuffer())), [80, 75, 3, 4]);
    assert.match(requested[2], /artifacts\/777\/zip$/);
  } finally {
    globalThis.fetch = originalFetch;
  }
});

test("status and download reject missing request IDs", async () => {
  const status = await worker.fetch(makeRequest("/status"), makeEnv());
  const download = await worker.fetch(makeRequest("/download"), makeEnv());
  assert.equal(status.status, 400);
  assert.equal(download.status, 400);
});


test("build rejects malformed HTTPS URLs and embedded credentials", async () => {
  const originalFetch = globalThis.fetch;
  globalThis.fetch = async () => {
    throw new Error("GitHub must not be called for an invalid website URL");
  };
  try {
    for (const websiteUrl of ["https://", "https://user:password@example.com", "http://example.com"]) {
      const response = await worker.fetch(
        makeRequest("/build", {
          method: "POST",
          body: { appName: "Demo", packageId: "com.example.demo", websiteUrl }
        }),
        makeEnv()
      );
      assert.equal(response.status, 400, websiteUrl);
      assert.match((await response.json()).error, /valid HTTPS/i);
    }
  } finally {
    globalThis.fetch = originalFetch;
  }
});


test("build rejects oversized splash image data before contacting GitHub", async () => {
  const originalFetch = globalThis.fetch;
  globalThis.fetch = async () => { throw new Error("GitHub must not be called for an oversized splash image"); };
  try {
    const response = await worker.fetch(makeRequest("/build", { method: "POST", body: {
      appName: "Demo", packageId: "com.example.demo", websiteUrl: "https://example.com", splashImageB64: "x".repeat(14001)
    } }), makeEnv());
    assert.equal(response.status, 413);
    assert.match((await response.json()).error, /splash image is too large/i);
  } finally { globalThis.fetch = originalFetch; }
});

test("build enforces a combined payload cap for HTML and image data", async () => {
  const originalFetch = globalThis.fetch;
  globalThis.fetch = async () => { throw new Error("GitHub must not be called for an oversized combined payload"); };
  try {
    const response = await worker.fetch(makeRequest("/build", { method: "POST", body: {
      appName: "Demo", packageId: "com.example.demo", websiteUrl: "https://example.com",
      websiteHtmlB64: "h".repeat(25000), iconPngB64: "i".repeat(20000), splashImageB64: "s".repeat(10000)
    } }), makeEnv());
    assert.equal(response.status, 413);
    assert.match((await response.json()).error, /combined/i);
  } finally { globalThis.fetch = originalFetch; }
});
