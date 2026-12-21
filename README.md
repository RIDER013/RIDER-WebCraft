# WebView App Template

A self-contained native Android WebView wrapper template. Configure the app in `app-config.json`, replace `branding/icon.png`, and build your own APK. No backend, cloud build service, login, API key, analytics, or AI service is included.

## Requirements
- JDK 17
- Android SDK Platform 35 and Android Build Tools
- Use the included Gradle wrapper (`./gradlew`)

## 5-minute setup
1. Edit `app-config.json`: set `appName`, a unique `applicationId`, and your HTTPS `websiteUrl`.
2. Set allowed hosts and feature flags as needed. Camera, microphone, location and ads default to disabled.
3. Replace `branding/icon.png` with a square PNG at least 512×512.
4. Push your changes to GitHub.
5. Open Actions → Build WebView App → Run workflow (or push to main).
6. Download the `app-debug-apk` artifact ZIP, extract it, then install the APK.

## Local build
Run these commands from the repository root:

```bash
./gradlew testDebugUnitTest assembleDebug
./gradlew -p buildSrc test
```

## Tests
The JVM tests cover config validation, URL policy and Android string escaping. Run the commands above before distributing.

## Release signing
Add these four GitHub Actions repository secrets before running the release workflow:
- `ANDROID_KEYSTORE_BASE64`
- `ANDROID_KEYSTORE_PASSWORD`
- `ANDROID_KEY_ALIAS`
- `ANDROID_KEY_PASSWORD`

The release workflow builds a signed APK and AAB, verifies the APK signature, and uploads both artifacts.

## Troubleshooting
- **Parsing failed**: the downloaded GitHub Actions artifact is a ZIP. Extract it before installing the APK.
- **Website does not load**: confirm `websiteUrl` uses HTTPS and the server is reachable.
- **External links**: add trusted hostnames to `allowedHosts` if they should stay inside the app.
- **Signing**: verify that all four signing secrets are configured correctly.

See [DOCUMENTATION.md](DOCUMENTATION.md) for full reskinning, signing and Play Store guidance.
