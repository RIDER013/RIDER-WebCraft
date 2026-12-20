# RIDER WebCraft Build API

This Cloudflare Worker keeps the GitHub Actions token on the server. Never put a GitHub token in the Android app.

## Configure and deploy

1. In the GitHub repository **Settings → Secrets and variables → Actions**, add these repository secrets:
   - `CLOUDFLARE_API_TOKEN` — a Cloudflare API token scoped to the intended account with permission to deploy Workers.
   - `CLOUDFLARE_ACCOUNT_ID` — the Cloudflare account ID that owns the Worker.
   - `WEBCRAFT_GITHUB_TOKEN` — a fine-grained GitHub token for `RIDER-WebCraft` with **Actions: write** and **Contents: read** permissions.
2. In GitHub, open **Actions → Deploy RIDER WebCraft Build Worker → Run workflow**. The workflow deploys the Worker from `backend/` and securely uploads `WEBCRAFT_GITHUB_TOKEN` as the Worker secret `GITHUB_TOKEN`. The token is not placed in the Android app or printed in workflow commands.
3. Open the deployed Worker URL followed by `/health`. A configured deployment should return `ok: true` and `buildConfigured: true`.
4. Open WebCraft → Settings → Cloud Build Service, save the deployed Worker HTTPS URL, and use **Test Connection**.

The Worker variables are already configured in `wrangler.toml`:
- `GITHUB_OWNER=RIDER013`
- `GITHUB_REPO=RIDER-WebCraft`
- `GITHUB_BRANCH=main`
- `WORKFLOW_FILE=build-customer-apk.yml`

The Worker secret is named `GITHUB_TOKEN`; it is managed by the deployment workflow from the GitHub repository secret `WEBCRAFT_GITHUB_TOKEN`.

## API

- `GET /health` — service health and basic configuration status.
- `POST /build` — submits a validated customer build request.
- `GET /status?id=<requestId>` — reports queued/building/completed/failed and a download endpoint.
- `GET /download?id=<requestId>` — returns the GitHub Actions artifact ZIP containing the APK.

The Worker validates app name, HTTPS URLs, package IDs, HTML/image payload sizes and theme color. `backend/wrangler.toml` configures a per-IP build limit of 3 requests per 60 seconds through a Cloudflare rate-limit binding. Review and adjust the limit for your deployment. This first implementation does not provide user accounts, billing, or per-customer quotas; do not treat it as a public commercial service until account-level abuse controls are added.
