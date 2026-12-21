# WebView App Template

A standalone native Android WebView wrapper template. Configure your website in `app-config.json`, add an app icon at `branding/icon.png`, and build an APK. This project has no backend, cloud build service, login, API keys, analytics, or AI service.

## Requirements
- JDK 17
- Android SDK Platform 35 and Android Build Tools 35
- Gradle 9.3.1 (use the repository-root Gradle wrapper)

## 5-minute setup
1. Edit `app-config.json`: set `appName`, a unique `applicationId`, and an HTTPS `websiteUrl`.
2. Add allowed hostnames and adjust feature flags. Camera, microphone, location and ads default to disabled.
3. Add or replace `branding/icon.png` with a square PNG at least 512×512. If omitted, the build generates a simple placeholder icon.
4. Push your changes to the `main` branch.
5. Open Actions → Build WebView App APK → Run workflow (or push a project change to main).
6. Download the `app-debug-apk` artifact ZIP, extract it, then install the APK.

## Configuration reference
- Identity: `appName`, `applicationId`, `versionName`, `versionCode`
- Website: `websiteUrl` (HTTPS only), `allowedHosts` (hostnames only), `userAgentSuffix`
- Appearance: `themeColor`, `statusBarStyle`, `splash.backgroundColor`, `splash.showLogo`
- Features: `pullToRefresh`, `offlineScreen`, `openExternalLinksInBrowser`, `fileUpload`, `fileDownload`, `nativeShare`, `backButtonHistory`, `showProgressBar`, `javascript`
- Runtime permissions: `permissions.camera`, `permissions.microphone`, `permissions.location` (all false by default)
- Ads: `ads.enabled`, `bannerUnitId`, `interstitialUnitId`, `interstitialEveryNPageLoads`, `adMobAppId`. Ads are optional and use Google's test IDs by default.

## Local build
Run these commands from the repository root:
```bash
./gradlew testDebugUnitTest assembleDebug
./gradlew -p buildSrc test
```

## Native share link
From the primary HTTPS page, a main-frame navigation to `webapp-share://share?text=Hello&title=Share` opens Android's native share chooser. The request is rejected from subframes, non-HTTPS pages, and other hosts. Malformed percent-encoding is ignored safely.

## Tests
JVM tests cover config validation, URL policy, native share request validation and Android string escaping.

## Troubleshooting
- **Parsing failed**: the downloaded GitHub Actions artifact is a ZIP. Extract it before installing the APK.
- **Website does not load**: confirm `websiteUrl` uses HTTPS and the server is reachable.
- **External links**: add trusted hostnames to `allowedHosts` if they should stay inside the app.
- **Signing**: configure `ANDROID_KEYSTORE_BASE64`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS`, and `ANDROID_KEY_PASSWORD` as GitHub Actions secrets before running the signed release workflow.

See [DOCUMENTATION.md](DOCUMENTATION.md) for full reskinning, signing and Play Store guidance.
