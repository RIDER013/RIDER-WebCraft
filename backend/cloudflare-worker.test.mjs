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
          nativeShare: true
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
  } finally {
    globalThis.fetch = originalFetch;
  }
});

test("build enforces the request content-length limit", async () => {
  const response = await worker.fetch(
    makeRequest("/build", {
      method: "POST",
      headers: { "Content-Length": "100001" },
      body: {}
    }),
    makeEnv()
  );
  assert.equal(response.status, 413);
});


test("build enforces the body limit even without a Content-Length header", async () => {
  const oversized = "x".repeat(100001);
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
