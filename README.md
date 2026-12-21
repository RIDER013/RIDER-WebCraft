# WR Runner — Android WebView App Template

WR Runner is a configurable native Android app shell that opens your website inside an Android WebView. It packages an existing HTTPS website as an installable Android app. It is a WebView wrapper, not a conversion of the website into a fully native Android application.

## What the app includes

The following features are controlled from the root `app-config.json` file:

- **Website loading:** Opens the configured HTTPS website in the app.
- **Trusted website hosts:** The main website host and hosts listed in `allowedHosts` can open inside the WebView.
- **External links:** HTTP/HTTPS links to other hosts can be opened using an external Android app/browser.
- **JavaScript:** Can be enabled or disabled.
- **Pull to refresh:** Swipe down to reload the current page.
- **Loading progress:** Shows a progress bar while a page is loading.
- **Offline/error screen:** Shows a configurable native error screen with a Retry button when the main page cannot load.
- **Back navigation:** Uses WebView page history when available before exiting the app.
- **File upload:** Opens Android's file chooser for website upload fields. Camera capture is conditional on the camera setting and website request.
- **File download:** Uses Android DownloadManager for HTTP/HTTPS downloads.
- **Native share:** The trusted main HTTPS page can open Android's share chooser using the documented share bridge.
- **Splash screen:** Uses a configurable background color and can show the generated app logo.
- **Theme and status bar:** Configurable theme color and light/dark status-bar icon style.
- **Optional AdMob:** Ads can be enabled and configured. Ads are disabled in the starter configuration.

## What is not included

- No built-in AI assistant, chatbot, backend, cloud service, account/login system, analytics service or API integration.
- No push notifications, biometric/PIN lock, in-app update system, bottom navigation or native rewrite of the website.
- Website login, payments, content, backend, responsive layout and website-specific features remain the responsibility of the website.
- Browser-generated `blob:` and `data:` downloads are not supported by Android DownloadManager.
- A successful CI build does not replace testing on the target Android devices.

## Requirements

- JDK 17.
- Android SDK Platform 35 and Android Build Tools 35.
- Git and a GitHub account for GitHub Actions builds.
- The Gradle wrapper included in this repository.
- Minimum Android version: Android 7.0 (API 24).

Android Studio is optional; a local build can be run with the included Gradle wrapper.

## Quick setup

1. Clone or download this repository.
2. Open `app-config.json`.
3. Set a unique `appName`, `applicationId`, `versionName`, `versionCode` and HTTPS `websiteUrl`.
4. Add only required trusted hostnames to `allowedHosts`. Use hostnames only, without scheme, port or path.
5. Optionally replace `branding/icon.png` with a square PNG at least 512 × 512 pixels.
6. Run the validation and tests.
7. Build a debug APK locally, or use the GitHub Actions workflow.

Do not change package declarations, Gradle source directories or Android manifest wiring just to rename the app. The app label and application ID are generated from `app-config.json`.

## Configuration reference

All app-specific settings are in the root `app-config.json`.

| Setting | Purpose |
| --- | --- |
| `appName` | Name displayed by Android. |
| `applicationId` | Unique Android package identity. Changing it creates a different app identity. |
| `versionName` | User-visible app version. |
| `versionCode` | Positive integer version code; increase it for each store update. |
| `websiteUrl` | Starting website URL; must use HTTPS. |
| `allowedHosts` | Additional trusted hostnames allowed inside the WebView. |
| `themeColor` | Six-digit hex theme/status-bar and generated icon background color. |
| `statusBarStyle` | `light` or `dark` status-bar icon appearance. |
| `userAgentSuffix` | Optional suffix appended to the WebView user agent. |
| `adMobAppId` | AdMob app ID used when ads are enabled. |

### Feature switches

The `features` object supports:

| Switch | What it controls |
| --- | --- |
| `javascript` | JavaScript execution in the WebView. |
| `pullToRefresh` | Swipe-down page refresh. |
| `offlineScreen` | Native main-frame load error/offline screen. |
| `openExternalLinksInBrowser` | Opens non-trusted HTTP/HTTPS hosts externally. |
| `fileUpload` | Website file chooser support. |
| `fileDownload` | Android DownloadManager for HTTP/HTTPS downloads. |
| `nativeShare` | Native Android share bridge. |
| `backButtonHistory` | WebView history navigation before Activity exit. |
| `showProgressBar` | Page-load progress indicator. |

### Android permissions

The `permissions` object supports `camera`, `microphone` and `location`. They are disabled by default. Enabling one adds its matching Android manifest permission, but the user must still grant runtime permission and the trusted website must request the feature. Camera, microphone and geolocation requests are restricted to the trusted host list.

Only enable permissions the website genuinely needs. Explain their purpose and provide an appropriate privacy policy before publishing.

### Splash, offline screen and ads

- `splash.backgroundColor`: splash background color.
- `splash.showLogo`: whether to show the generated app logo on splash.
- `offline.title`, `offline.message`, `offline.buttonText`: offline/error screen text and Retry button.
- `ads.enabled`: enables or disables the AdMob implementation.
- `ads.bannerUnitId`, `ads.interstitialUnitId`: configured ad unit IDs.
- `ads.interstitialEveryNPageLoads`: configured page-load interval for interstitial ads.

The starter config has ads disabled and uses Google's official test IDs. Do not publish test ad IDs as production monetization. Replace them with IDs from your own AdMob account only after configuring applicable consent and privacy requirements.

## Website and link security

- The configured main website must use HTTPS.
- The main host and `allowedHosts` are treated as trusted internal hosts.
- Other HTTP/HTTPS hosts open externally when `openExternalLinksInBrowser` is enabled.
- `tel:`, `mailto:`, `sms:` and `geo:` links can be handed to Android apps.
- Unsupported schemes such as `javascript:`, `intent:`, `file:` and `content:` are blocked by the URL policy.
- URLs containing embedded credentials are blocked.
- Mixed content and WebView file/content access are disabled.

Keep the trusted-host list short. Add only domains you control or specifically need.

## Native share bridge

The trusted main HTTPS page can open Android's share chooser by navigating the main frame to a URL like:

```text
webapp-share://share?text=Hello%20world&title=Share
```

The request must originate from the main frame while the current page is on the configured main HTTPS host. Requests from subframes, other hosts, HTTP pages or malformed URL encoding are rejected. Sharing is disabled when `features.nativeShare` is false. This is a limited text-and-title share bridge, not a general JavaScript interface.

## Local validation and debug build

Run these commands from the repository root:

```bash
./gradlew validateAppConfig
./gradlew -p buildSrc test
./gradlew testDebugUnitTest
./gradlew assembleDebug
./gradlew generateIcons
```

On Windows PowerShell:

```powershell
.\gradlew.bat validateAppConfig
.\gradlew.bat -p buildSrc test
.\gradlew.bat testDebugUnitTest
.\gradlew.bat assembleDebug
.\gradlew.bat generateIcons
```

The debug APK is created under:

```text
app/build/outputs/apk/debug/
```

A **debug APK** is for development/testing and is signed with the Android debug key. It is not the signed production release APK.

## GitHub Actions builds

The repository contains separate workflows for testing/debug builds and signed release builds:

- **Build WebView App APK:** validates the app config, runs buildSrc tests and Android JVM unit tests, builds a debug APK and uploads it as an artifact. Extract the downloaded artifact ZIP to get the APK.
- **Test Only:** runs configuration validation and test tasks without producing a distributable APK.
- **WR Runner Release APK:** manually triggered workflow that builds and uploads the signed release APK.

The release workflow does not start just because README or app source files are updated. Open GitHub → Actions → **WR Runner Release APK** → **Run workflow** to start it.

## Signed Release APK setup

Before running the release workflow, configure these four repository Actions secrets:

- `ANDROID_KEYSTORE_BASE64`: base64-encoded release keystore.
- `ANDROID_KEYSTORE_PASSWORD`: keystore password.
- `ANDROID_KEY_ALIAS`: key alias.
- `ANDROID_KEY_PASSWORD`: key password.

The workflow decodes the keystore into the runner's temporary directory and builds a signed release APK. The workflow verifies that the APK file exists before uploading the artifact. A successful build and signature verification should be confirmed from the completed workflow run before distributing the APK.

For local signing, provide `ANDROID_KEYSTORE_PATH`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS` and `ANDROID_KEY_PASSWORD` as environment variables, or use the ignored root-level `keystore.properties` file with `storeFile`, `storePassword`, `keyAlias` and `keyPassword` entries.

**Never commit or share the keystore, signing passwords or signing properties file.** Keep a secure backup of the original release keystore. Losing it can prevent future updates from being signed with the same app identity.

## Before publishing

- Confirm that you own the website or have permission to package it.
- Test website navigation, external links, file upload/download, sharing, offline behavior and back navigation on real devices.
- Test camera, microphone or location only if enabled and actually required.
- Review privacy disclosures and applicable app-store policies.
- Replace AdMob test IDs before production monetization.
- Confirm app name, icon, package ID and version details.
- A successful APK build does not guarantee Google Play approval.

## Troubleshooting

| Problem | What to check |
| --- | --- |
| Config validation fails | Check JSON syntax, HTTPS URL, package ID, version code and hex colors. |
| Website does not load | Confirm `websiteUrl` is reachable and uses HTTPS. |
| A link opens outside the app | Add its hostname to `allowedHosts` only if it is trusted and should open internally. |
| Camera/microphone/location unavailable | Check the config switch, Android runtime permission and trusted website request. |
| Upload chooser does not open | Confirm `features.fileUpload` is enabled and the device has a compatible picker. |
| Download does not start | Confirm `features.fileDownload` is enabled and the URL is HTTP/HTTPS; `blob:` and `data:` are unsupported. |
| Share chooser does not open | Confirm `features.nativeShare` is enabled and the request comes from the trusted main HTTPS page. |
| Release signing fails | Check all four secrets, keystore base64 value, alias and passwords. |
| Installed app appears as a different app | Check `applicationId`; changing it creates a new Android package identity. |

For more detail, see `DOCUMENTATION.md`.
