# WebView App Template — Buyer Documentation

This repository is a native Android WebView wrapper. It loads one HTTPS website inside an Android app and lets the buyer configure the app identity and supported behavior through `app-config.json`.

## 1. Requirements

- JDK 17.
- Android SDK Platform 35 and Android Build Tools 35.0.0.
- Git and a GitHub account for Actions builds.
- Android Studio is optional; the included Gradle wrapper can build from a terminal.
- Minimum supported Android version: Android 7.0 (API 24), as configured by `minSdk`.

The project uses the Gradle wrapper checked into this repository. Do not replace the wrapper version unless you have verified the Android Gradle Plugin compatibility.

## 2. Quick setup

1. Clone or download this repository.
2. Open `app-config.json` in a text editor.
3. Set a unique Android `applicationId`, app name, version and HTTPS website URL (see the field reference below).
4. Add any additional trusted website hostnames to `allowedHosts`, without a scheme or path.
5. Optionally replace `branding/icon.png` with your own square PNG, at least 512 × 512 pixels.
6. Run the validation and tests before building.
7. Build a debug APK locally or push the project to GitHub and use the **Build WebView App APK** workflow.

Do not change package declarations, Gradle source directories or Android manifest wiring just to rename the app. The app label and application ID are configured from `app-config.json`.

## 3. Configuration reference

All app-specific configuration is in the repository-root `app-config.json`. Keep valid JSON syntax: use double quotes, do not add comments, and do not leave trailing commas.

| Field | Purpose |
| --- | --- |
| `appName` | App label shown by Android. |
| `applicationId` | Unique dotted Android package ID, for example `com.company.siteapp`. Choose carefully: changing it creates a different Android app identity. |
| `versionName` | User-visible version string. |
| `versionCode` | Positive integer used by Android and app stores. Increase it for every store update. |
| `websiteUrl` | Starting page. Must be a valid HTTPS URL without embedded username/password. |
| `allowedHosts` | Additional hostnames allowed inside the WebView. Use hostnames only, such as `shop.example.org`; no scheme, port or path. |
| `themeColor` | Six-digit hex color used for the status bar and generated icon background. |
| `statusBarStyle` | `light` or `dark`; selects the status-bar icon appearance. |
| `userAgentSuffix` | Optional text appended to the WebView user-agent string. |
| `adMobAppId` | AdMob application ID used when ads are enabled. The supplied default is Google's test app ID. |

### Feature switches

The `features` object supports:

- `javascript`: enables or disables JavaScript (default true).
- `pullToRefresh`: enables swipe-to-refresh (default true).
- `offlineScreen`: shows the native offline/error panel for main-frame loading errors (default true).
- `openExternalLinksInBrowser`: sends HTTP/HTTPS links to hosts outside the trusted host list to an external Android handler when true. When false, those HTTP/HTTPS links are allowed to navigate in the WebView.
- `fileUpload`: enables the WebView file chooser (default true).
- `fileDownload`: enables Android DownloadManager for HTTP/HTTPS downloads (default true).
- `nativeShare`: enables the native share bridge (default true).
- `backButtonHistory`: navigates WebView history when possible before the Activity exits (default true).
- `showProgressBar`: shows the page-load progress bar (default true).

### Permissions

The `permissions` object has `camera`, `microphone` and `location` booleans. They are false in the starter configuration. Enabling a setting adds the matching Android manifest permission, but access still depends on a runtime user grant and a request from the trusted main website. Camera and microphone WebView requests are restricted to the trusted host list; geolocation is restricted to the same list. Android can still deny access.

Only enable permissions that the website genuinely needs. Explain the purpose to users and provide an appropriate privacy policy before publishing.

### Splash screen and offline text

- `splash.backgroundColor`: six-digit hex background color.
- `splash.showLogo`: whether the generated launcher icon is shown in the splash screen.
- `offline.title`, `offline.message`, `offline.buttonText`: text displayed by the native offline panel and Retry button.

### Ads

Set `ads.enabled` to true to include the AdMob implementation. The supplied app and unit IDs are Google's official test IDs; replace them with IDs belonging to your own AdMob account before production use. `bannerUnitId` and `interstitialUnitId` configure the ad units. `interstitialEveryNPageLoads` controls the configured page-load interval.

If ads are disabled, the no-ads implementation is selected at build time. Do not publish test ad IDs as production monetization.

## 4. Website and URL behavior

- The configured website must use HTTPS.
- The main website host and entries in `allowedHosts` are treated as internal and load in the WebView.
- Other HTTP/HTTPS hosts are sent to an external Android handler when `openExternalLinksInBrowser` is true.
- `tel:`, `mailto:`, `sms:` and `geo:` links are handed to Android apps.
- Unsupported schemes such as `javascript:`, `intent:`, `file:` and `content:` are blocked by the URL policy.
- URLs containing embedded credentials are blocked.
- Mixed content and WebView file/content access are disabled.

Keep the trusted-host list short. Only add domains controlled by you or required by your website.

## 5. Native share bridge

The trusted main HTTPS page can open Android's share chooser by navigating the main frame to a URL like:

```text
webapp-share://share?text=Hello%20world&title=Share
```

The request must originate from the main frame while the current page is on the configured main HTTPS host. Requests from subframes, other hosts, HTTP pages or malformed URL encoding are rejected. Sharing is disabled when `features.nativeShare` is false.

The bridge shares plain text and a title; it is not a general JavaScript interface.

## 6. File upload and download

- Uploads use Android's file chooser. If camera permission is enabled and the website requests capture, the chooser can include a camera option.
- Downloads use Android DownloadManager for HTTP and HTTPS URLs.
- Browser-generated `blob:` and `data:` downloads are not supported by Android DownloadManager in this template and display a message instead.
- Device behavior can vary by Android version and installed apps. Test the upload and download flows on the devices you intend to support.

## 7. Launcher icon

Replace `branding/icon.png` with a square PNG of at least 512 × 512 pixels. The build generates density-specific launcher icons and the adaptive icon resources. If the supplied file is missing, the build generates a simple placeholder icon. If the file exists but is not a valid PNG or does not meet the dimensions, the build fails.

## 8. Local build and tests

From the repository root:

```bash
./gradlew validateAppConfig
./gradlew -p buildSrc test
./gradlew testDebugUnitTest
./gradlew assembleDebug
```

On Windows PowerShell:

```powershell
.\gradlew.bat validateAppConfig
.\gradlew.bat -p buildSrc test
.\gradlew.bat testDebugUnitTest
.\gradlew.bat assembleDebug
```

The debug APK is created under:

```text
app/build/outputs/apk/debug/
```

A debug APK is for development/testing and is signed with the Android debug key. It is not the signed production release.

## 9. GitHub Actions

The **Build WebView App APK** workflow runs for pull requests, pushes to `main`, and manual dispatch. It validates the config, runs the buildSrc tests and Android JVM unit tests, builds a debug APK, and uploads it as the `app-debug-apk` artifact. Download the artifact ZIP from the completed workflow run and extract it to obtain the APK.

The **Test Only** workflow runs on pull requests and manual dispatch. It validates configuration and runs the two test tasks without creating a distributable APK.

## 10. Signed release

The **Release WebView App** workflow is manually triggered. Add these four repository Actions secrets:

- `ANDROID_KEYSTORE_BASE64`: base64-encoded upload keystore file.
- `ANDROID_KEYSTORE_PASSWORD`: keystore password.
- `ANDROID_KEY_ALIAS`: key alias.
- `ANDROID_KEY_PASSWORD`: key password.

The workflow decodes the keystore into the runner's temporary directory, builds a signed release APK and AAB, verifies the APK signature, and uploads the release artifacts. Keep the original keystore and passwords backed up securely. Never commit a keystore, passwords, or signing properties to Git.

For local signing, provide `ANDROID_KEYSTORE_PATH`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS` and `ANDROID_KEY_PASSWORD` as environment variables. Alternatively, the Gradle configuration reads an ignored root-level `keystore.properties` file with `storeFile`, `storePassword`, `keyAlias` and `keyPassword` entries. Do not share these secrets.

## 11. Google Play and privacy checklist

A successful APK build does not guarantee Google Play approval. Before submitting:

- Review current Google Play policies for WebView apps, minimum functionality, repetitive content, user data and ads.
- Make sure you own the website and have permission to package its content.
- Provide a privacy policy if your app or website collects or shares personal data, uses camera/microphone/location, or displays ads as required by applicable policy.
- Complete the Play Console Data safety form accurately.
- Request only permissions needed by the website and explain them clearly.
- Replace AdMob test IDs with your own production IDs only after configuring the account and consent requirements.
- Test the release build, website navigation, permissions, file picker, downloads, sharing, offline behavior and back navigation on real devices.
- Confirm app name, icon, screenshots, store listing and version details before release.

This repository does not provide legal advice or guarantee store acceptance. Check the latest official Play Console requirements before publishing.

## 12. Troubleshooting

| Symptom | Check |
| --- | --- |
| Config validation fails | Confirm JSON syntax, HTTPS URL, package ID, version code and hex colors. |
| Website stays outside or is blocked | Check the exact hostname and whether it belongs in `allowedHosts`. |
| Camera/microphone/location is unavailable | Confirm the related config switch is true, Android permission is granted, the request comes from a trusted HTTPS origin, and the website itself requests the feature. |
| Upload chooser does not open | Confirm `features.fileUpload` is true and the device has a compatible picker app. |
| Download does not start | Confirm `features.fileDownload` is true and the URL is HTTP/HTTPS; `blob:` and `data:` downloads are unsupported. |
| Share chooser does not open | Confirm `features.nativeShare` is true and the bridge request comes from the trusted main HTTPS page. |
| Release signing fails | Check all four secrets, keystore encoding, alias and passwords. |
| Android Studio reports a different app identity | Check `applicationId`; changing it creates a new package identity. |

## 13. Current limitations

- This is a WebView wrapper, not a native rewrite of the website.
- Website-specific login, payments, content, backend behavior and responsive layout remain the responsibility of the website.
- Push notifications, biometric/PIN lock, in-app updates, bottom navigation and app-level dark-mode override are not included.
- Device-specific behavior must be verified on physical devices; CI unit tests cannot replace that testing.
