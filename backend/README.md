# RIDER WebCraft Build API

This Cloudflare Worker keeps the GitHub Actions token on the server. Never put a GitHub token in the Android app.

## Configure

1. Install Wrangler and authenticate with the Cloudflare account that will host the Worker.
2. From this folder, set the server-only secret:
   - `wrangler secret put GITHUB_TOKEN` — a fine-grained GitHub token for RIDER-WebCraft with Actions: write and Contents: read permissions.
3. Confirm the Worker variables in `wrangler.toml`:
   - `GITHUB_OWNER=RIDER013`
   - `GITHUB_REPO=RIDER-WebCraft`
   - `GITHUB_BRANCH=main`
   - `WORKFLOW_FILE=build-customer-apk.yml`
4. Deploy with `wrangler deploy`, or use the repository's **Deploy RIDER WebCraft Build Worker** workflow after adding the GitHub repository secrets `CLOUDFLARE_API_TOKEN` and `CLOUDFLARE_ACCOUNT_ID`.
5. Open the deployed Worker URL followed by `/health`. A configured deployment should return `ok: true` and `buildConfigured: true`.
6. Open WebCraft → Settings → Cloud Build Service and save the deployed Worker HTTPS URL.

The Cloudflare API token should be scoped to the intended Cloudflare account and Worker deployment permissions. The GitHub Actions token remains a separate Cloudflare Worker secret named `GITHUB_TOKEN`.

## API

- `GET /health` — service health and basic configuration status.
- `POST /build` — submits a validated customer build request.
- `GET /status?id=<requestId>` — reports queued/building/completed/failed and a download endpoint.
- `GET /download?id=<requestId>` — returns the GitHub Actions artifact ZIP containing the APK.

The Worker validates app name, HTTPS URLs, package IDs, HTML/image payload sizes and theme color. `backend/wrangler.toml` configures a per-IP build limit of 3 requests per 60 seconds through a Cloudflare rate-limit binding. Review and adjust the limit for your deployment. This first implementation does not provide user accounts, billing, or per-customer quotas; do not treat it as a public commercial service until account-level abuse controls are added.
