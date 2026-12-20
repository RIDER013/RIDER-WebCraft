const corsHeaders = {
  "Access-Control-Allow-Origin": "*",
  "Access-Control-Allow-Methods": "GET,POST,OPTIONS",
  "Access-Control-Allow-Headers": "Content-Type",
  "Access-Control-Max-Age": "86400"
};

function json(data, status = 200) {
  return new Response(JSON.stringify(data), {
    status,
    headers: { ...corsHeaders, "Content-Type": "application/json; charset=utf-8" }
  });
}

function validWebsiteUrl(value) {
  if (!value || value.length > 2048) return false;
  try {
    const parsed = new URL(value);
    return parsed.protocol === "https:" && Boolean(parsed.hostname) &&
      !parsed.username && !parsed.password;
  } catch {
    return false;
  }
}

function validPackageId(value) {
  return /^[A-Za-z][A-Za-z0-9_]*(\.[A-Za-z][A-Za-z0-9_]*)+$/.test(value);
}

async function readLimitedBody(request, maxBytes) {
  const reader = request.body?.getReader();
  if (!reader) return "";
  const chunks = [];
  let totalBytes = 0;
  while (true) {
    const { done, value } = await reader.read();
    if (done) break;
    totalBytes += value.byteLength;
    if (totalBytes > maxBytes) {
      await reader.cancel();
      throw new RangeError("Build request is too large");
    }
    chunks.push(value);
  }
  const bytes = new Uint8Array(totalBytes);
  let offset = 0;
  for (const chunk of chunks) {
    bytes.set(chunk, offset);
    offset += chunk.byteLength;
  }
  return new TextDecoder().decode(bytes);
}

async function github(env, path, options = {}) {
  return fetch("https://api.github.com" + path, {
    ...options,
    headers: {
      "Accept": "application/vnd.github+json",
      "Authorization": "Bearer " + env.GITHUB_TOKEN,
      "X-GitHub-Api-Version": "2022-11-28",
      "User-Agent": "RIDER-WebCraft-Builder",
      ...(options.headers || {})
    }
  });
}

async function findRun(env, requestId) {
  const owner = env.GITHUB_OWNER;
  const repo = env.GITHUB_REPO;
  const workflow = env.WORKFLOW_FILE || "build-customer-apk.yml";
  const response = await github(env, `/repos/${owner}/${repo}/actions/workflows/${workflow}/runs?per_page=100`);
  if (!response.ok) throw new Error("Unable to read build status from GitHub");
  const data = await response.json();
  return (data.workflow_runs || []).find(run => (run.display_title || run.name || "").includes(requestId)) || null;
}

export default {
  async fetch(request, env) {
    if (request.method === "OPTIONS") return new Response(null, { headers: corsHeaders });
    const url = new URL(request.url);

    try {
      if (request.method === "GET" && url.pathname === "/health") {
        return json({ ok: true, service: "RIDER WebCraft Build API", buildConfigured: Boolean(env.GITHUB_TOKEN && env.BUILD_LIMITER && env.GITHUB_OWNER && env.GITHUB_REPO) });
      }

      if (request.method === "POST" && url.pathname === "/build") {
        if (!env.BUILD_LIMITER) return json({ error: "Build rate limiter is not configured" }, 503);
        const clientIp = request.headers.get("CF-Connecting-IP") || "unknown";
        const limit = await env.BUILD_LIMITER.limit({ key: clientIp });
        if (!limit.success) return json({ error: "Too many build requests. Please wait one minute and try again." }, 429);
        const declaredLength = Number(request.headers.get("Content-Length") || 0);
        if (Number.isFinite(declaredLength) && declaredLength > 160000) {
          return json({ error: "Build request is too large" }, 413);
        }
        if (!env.GITHUB_TOKEN) return json({ error: "Build service is not configured" }, 503);
        let rawBody;
        try {
          rawBody = await readLimitedBody(request, 160000);
        } catch (error) {
          if (error instanceof RangeError) return json({ error: error.message }, 413);
          throw error;
        }
        let body;
        try {
          body = JSON.parse(rawBody);
        } catch {
          return json({ error: "Invalid JSON request body" }, 400);
        }
        if (!body || typeof body !== "object" || Array.isArray(body)) {
          return json({ error: "Request body must be a JSON object" }, 400);
        }
        const requestId = crypto.randomUUID();
        const appName = String(body.appName || "").trim();
        const packageId = String(body.packageId || "").trim();
        const websiteUrl = String(body.websiteUrl || "").trim();
        const websiteHtmlB64 = String(body.websiteHtmlB64 || "");
        const iconPngB64 = String(body.iconPngB64 || "");
        const splashImageB64 = String(body.splashImageB64 || "");
        const themeColor = String(body.themeColor || "#55B8F2");
        const statusBarAppearance = String(body.statusBarAppearance || "Dark");

        if (!appName || appName.length > 40) return json({ error: "App name must contain 1-40 characters" }, 400);
        if (!validPackageId(packageId)) return json({ error: "Invalid Android package ID" }, 400);
        if (!websiteUrl && !websiteHtmlB64) return json({ error: "A website URL or built-in website is required" }, 400);
        if (websiteUrl && !validWebsiteUrl(websiteUrl)) return json({ error: "Enter a valid HTTPS website URL without embedded credentials" }, 400);
        if (websiteHtmlB64.length > 60000) return json({ error: "Built-in website is too large" }, 413);
        if (iconPngB64.length > 60000) return json({ error: "Launcher icon is too large" }, 413);
        if (splashImageB64.length > 36000) return json({ error: "Splash image is too large" }, 413);
        if (websiteHtmlB64.length + iconPngB64.length + splashImageB64.length > 130000) return json({ error: "Combined website and image data is too large" }, 413);
        if (!/^#[0-9A-Fa-f]{6}$/.test(themeColor)) return json({ error: "Invalid theme color" }, 400);
        if (!["Dark", "Light", "Transparent"].includes(statusBarAppearance)) return json({ error: "Invalid status bar style" }, 400);

        const dispatch = await github(env, `/repos/${env.GITHUB_OWNER}/${env.GITHUB_REPO}/actions/workflows/${env.WORKFLOW_FILE || "build-customer-apk.yml"}/dispatches`, {
          method: "POST",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify({
            ref: env.GITHUB_BRANCH || "main",
            inputs: {
              request_id: requestId,
              app_name: appName,
              package_id: packageId,
              website_url: websiteUrl,
              website_html_b64: websiteHtmlB64,
              icon_png_b64: iconPngB64,
              splash_image_b64: splashImageB64,
              theme_color: themeColor,
              pull_to_refresh: String(!!body.pullToRefresh),
              offline_screen: String(!!body.offlineScreen),
              external_links: String(!!body.externalLinks),
              native_share: String(!!body.nativeShare),
              file_upload: String(!!body.fileUpload),
              file_download: String(!!body.fileDownload),
              back_button_handling: String(!!body.backButtonHandling),
              status_bar_appearance: statusBarAppearance
            }
          })
        });
        if (dispatch.status !== 204) {
          const details = await dispatch.text();
          return json({ error: "GitHub rejected the build request", details: details.slice(0, 300) }, 502);
        }
        return json({ requestId, status: "queued", message: "Build request accepted" }, 202);
      }

      if (request.method === "GET" && url.pathname === "/status") {
        const requestId = url.searchParams.get("id");
        if (!requestId || requestId.length > 64) return json({ error: "A valid request ID is required" }, 400);
        const run = await findRun(env, requestId);
        if (!run) return json({ requestId, status: "queued" });
        const result = {
          requestId,
          status: run.status === "completed" ? (run.conclusion === "success" ? "completed" : "failed") : run.status,
          runUrl: run.html_url,
          startedAt: run.run_started_at || null,
          completedAt: run.updated_at || null
        };
        if (result.status === "completed") {
          const artifactsResponse = await github(env, `/repos/${env.GITHUB_OWNER}/${env.GITHUB_REPO}/actions/runs/${run.id}/artifacts`);
          if (artifactsResponse.ok) {
            const artifacts = await artifactsResponse.json();
            const artifact = (artifacts.artifacts || []).find(item => item.name === `customer-apk-${requestId}`);
            if (artifact) result.downloadUrl = `${url.origin}/download?id=${encodeURIComponent(requestId)}`;
          }
        }
        return json(result);
      }

      if (request.method === "GET" && url.pathname === "/download") {
        const requestId = url.searchParams.get("id");
        if (!requestId || requestId.length > 64) return json({ error: "A valid request ID is required" }, 400);
        const run = await findRun(env, requestId);
        if (!run || run.status !== "completed" || run.conclusion !== "success") return json({ error: "Build is not ready" }, 409);
        const artifactsResponse = await github(env, `/repos/${env.GITHUB_OWNER}/${env.GITHUB_REPO}/actions/runs/${run.id}/artifacts`);
        if (!artifactsResponse.ok) return json({ error: "Unable to find build artifact" }, 502);
        const artifacts = await artifactsResponse.json();
        const artifact = (artifacts.artifacts || []).find(item => item.name === `customer-apk-${requestId}`);
        if (!artifact) return json({ error: "APK artifact not found" }, 404);
        const download = await github(env, `/repos/${env.GITHUB_OWNER}/${env.GITHUB_REPO}/actions/artifacts/${artifact.id}/zip`);
        if (!download.ok) return json({ error: "Unable to download APK artifact" }, 502);
        return new Response(download.body, {
          headers: {
            ...corsHeaders,
            "Content-Type": "application/zip",
            "Content-Disposition": `attachment; filename="webcraft-${requestId}.zip"`,
            "Cache-Control": "no-store"
          }
        });
      }

      return json({ error: "Not found" }, 404);
    } catch (error) {
      return json({ error: error.message || "Build service error" }, 500);
    }
  }
};
