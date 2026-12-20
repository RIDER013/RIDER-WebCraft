# RIDER WebCraft

RIDER WebCraft is an Android app that lets a user create a simple website or wrap an existing HTTPS website, customize the app identity and options, and request a generated Android APK.

## Current features

- Native Android app built with Kotlin and Jetpack Compose.
- Local project storage using Room.
- Two website sources:
  - Existing HTTPS website URL.
  - Built-in responsive landing page editor with heading, description, about text and an optional contact link.
- Preview for built-in pages inside WebCraft.
- App name, package ID, theme selection, optional custom launcher icon, and optional custom splash image.
- Configurable WebView options in the customer APK template: pull-to-refresh, offline fallback, external-link handling, file upload, downloads and native share via a WebView URL scheme.
- Cloud build request client with status refresh and downloadable build package.

## Important: cloud build setup

The app does not contain a GitHub token. A separate Cloudflare Worker keeps that secret on the server and starts the GitHub Actions workflow.

1. Deploy the Worker in `backend/` using the instructions in [backend/README.md](backend/README.md).
2. Configure a fine-grained GitHub token as the Worker secret `GITHUB_TOKEN`. It needs Actions: write and Contents: read for this repository.
3. Add Cloudflare rate limiting and abuse protection before allowing public use.
4. Open WebCraft → Settings → Cloud Build Service and paste the deployed Worker HTTPS URL.
5. Create a project, then choose Generate APK. The app checks the build status, downloads the build archive, extracts the APK, and saves the APK in Downloads.

The GitHub token must never be placed in the Android app or committed to this repository.

## Build a signed release for distribution

The workflow `.github/workflows/release.yml` builds both a signed APK and a signed Android App Bundle (AAB). It requires a private upload keystore; never commit the keystore or its passwords.

Before running **Actions → Build Signed RIDER WebCraft Release → Run workflow**, add these repository Actions secrets:

- `ANDROID_KEYSTORE_BASE64` — the upload keystore file encoded as Base64.
- `ANDROID_KEYSTORE_PASSWORD` — keystore password.
- `ANDROID_KEY_ALIAS` — alias of the upload key.
- `ANDROID_KEY_PASSWORD` — key password.

Keep a secure offline backup of the keystore and passwords. Losing the upload key can complicate future app updates. The workflow publishes build artifacts only; store listing, policy declarations, review and publication remain a manual owner task. Increment `versionCode` in `app/build.gradle.kts` before each subsequent store release.

## Build the WebCraft Android app

Requirements: JDK 17 and Android SDK installed.

```bash
./gradlew testDebugUnitTest assembleDebug
```

The Android CI workflow runs tests and uploads a debug APK artifact for seven days.

## Build a customer APK manually

The customer Android template is in `builder-template/`. The workflow `.github/workflows/build-customer-apk.yml` accepts the app name, package ID, website URL or built-in HTML, theme color and supported WebView options. It builds a debug APK and uploads it as a workflow artifact.

## Current limitations

- The built-in Website Builder currently creates a single responsive landing page, not a full multi-page drag-and-drop website editor.
- Custom splash images are displayed as a full-screen loading overlay until the website finishes its first load.
- Camera and microphone permissions are intentionally not offered until their native WebView permission flow is implemented.
- When native share is enabled, website JavaScript can open the Android share sheet with `window.location.href = 'rider-share://share?text=' + encodeURIComponent('Text to share')`. This is handled as a navigation request; no JavaScript interface is exposed to webpage frames.
- The cloud Worker must be deployed and protected before build requests can work. This repository does not include a deployed backend URL or a GitHub token.
- Customer APKs are currently debug-signed by the CI build and delivered through a ZIP artifact; WebCraft now extracts the APK and saves it in Downloads. A customer-owned production release-signing flow is still required before commercial distribution.
- Physical-device testing is still required for WebView file upload/download and generated APK behavior.

## Privacy and security

Project drafts are stored locally on the device. When a user submits a build, the selected app configuration and (for built-in websites) its HTML are sent to the configured Worker and GitHub Actions build process. Do not send private or sensitive website content. The public Worker endpoint needs rate limiting and abuse protection before commercial release.
