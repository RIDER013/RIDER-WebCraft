# RIDER WebCraft Build API

This Cloudflare Worker keeps the GitHub Actions token on the server. Never put a GitHub token in the Android app.

## Configure

1. Install Wrangler and authenticate with the Cloudflare account that will host the Worker.
2. From this folder, set the server-only secrets:
   - `wrangler secret put GITHUB_TOKEN` — a fine-grained GitHub token for RIDER-WebCraft with Actions: write and Contents: read permissions.
3. Set Worker variables:
   - `GITHUB_OWNER=RIDER013`
   - `GITHUB_REPO=RIDER-WebCraft`
   - `GITHUB_BRANCH=main`
   - `WORKFLOW_FILE=build-customer-apk.yml`
4. Deploy with `wrangler deploy`.
5. The Android app must use the deployed Worker URL as its Build API endpoint.

## API

- `GET /health` — service health.
- `POST /build` — submits a validated customer build request.
- `GET /status?id=<requestId>` — reports queued/building/completed/failed and a download endpoint.
- `GET /download?id=<requestId>` — returns the GitHub Actions artifact ZIP containing the APK.

The Worker validates app name, HTTPS URLs, package IDs, HTML size and theme color. Add Cloudflare rate limiting / abuse protection before making the endpoint public. This first implementation does not provide user accounts or quotas; do not treat it as a public commercial service until those controls are configured.
