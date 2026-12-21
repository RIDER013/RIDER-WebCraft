# WebView App Template

A standalone native Android WebView source-code product. A buyer edits one file, `app-config.json`, then builds an APK with GitHub Actions or Gradle. No backend, cloud service, login, API keys, analytics, AI API or `.env` file is required.

## Requirements
- JDK 17
- Android SDK Platform 35 and Android Build Tools 35
- Use the included Gradle wrapper

## 5-minute quick start
1. Edit `app-config.json`: set `appName`, `applicationId`, and your HTTPS `websiteUrl`.
2. Replace `branding/icon.png` with a square PNG at least 512×512 pixels.
3. Push changes to the `main` branch.
4. Open GitHub → Actions → **Build WebView App APK** and run the workflow if it did not start from your push.
5. Download the `app-debug-apk` artifact.
6. The artifact is a ZIP file. Extract it first, then install the APK inside.

## Configuration
All buyer-facing app settings are in `app-config.json`: app identity and version, website URL, allowed hosts, theme, status bar style, optional user-agent suffix, WebView features, Android runtime permissions, splash screen, offline text and optional AdMob settings.

Camera, microphone, location and ads are disabled by default. Only enable a permission when the website needs it. The default AdMob unit IDs and app ID are Google's official test IDs.

The main website and entries in `allowedHosts` open inside the app. Other HTTP/HTTPS hosts open externally when `openExternalLinksInBrowser` is enabled. Unknown and unsafe URL schemes are blocked.

## Local build
Run from the repository root:
```bash
./gradlew validateAppConfig
./gradlew -p buildSrc test
./gradlew testDebugUnitTest
./gradlew assembleDebug
./gradlew generateIcons
```
The debug APK is written to `app/build/outputs/apk/debug/`.

## Signed release
Configure these GitHub Actions secrets before running the manual **Release WebView App** workflow:
- `ANDROID_KEYSTORE_BASE64`
- `ANDROID_KEYSTORE_PASSWORD`
- `ANDROID_KEY_ALIAS`
- `ANDROID_KEY_PASSWORD`

For local signing, provide `ANDROID_KEYSTORE_PATH` and the password/alias environment variables, or use the ignored `keystore.properties` file. Never commit signing files or passwords.

## Native share bridge
The primary HTTPS page can request Android's share chooser with a main-frame navigation to:
```text
webapp-share://share?text=Hello&title=Share
```
Requests from subframes, HTTP pages, other hosts or malformed encoded values are ignored.

## Troubleshooting
- **Parsing failed**: the downloaded GitHub Actions artifact is a ZIP. Extract it before installing the APK.
- **Website does not load**: check that `websiteUrl` uses HTTPS and that the site is reachable.
- **A link opens outside the app**: add its hostname to `allowedHosts` if it should be internal.
- **Release signing fails**: confirm all four signing secrets are present and the keystore matches the alias and passwords.

Full reskinning, signing and Play Store documentation will be added separately: [DOCUMENTATION.md](DOCUMENTATION.md).
