# WebView App Template

A self-contained native Android WebView wrapper template. Buyers edit only `app-config.json`, replace `branding/icon.png`, and build their own APK. No backend, cloud build service, login, API key, analytics, or AI service is included.

## Requirements
- JDK 17
- Android SDK Platform 35 and Android Build Tools
- Gradle 8.9+ (the repository root also contains a Gradle wrapper)

## 5-minute setup
1. Edit `app-config.json`: set `appName`, a unique `applicationId`, and your HTTPS `websiteUrl`.
2. Set allowed hosts and feature flags as needed. Camera, microphone, location and ads default to disabled.
3. Replace `branding/icon.png` with a square PNG at least 512×512.
4. Push your changes to GitHub.
5. Open Actions → Build WebView App Template APK → Run workflow (or push to main).
6. Download the `app-debug-apk` artifact ZIP, extract it, then install the APK.

## Local build
From this directory, use the repository's root wrapper:
```bash
../../gradlew -p . testDebugUnitTest assembleDebug
``
For buildSrc validation:
```bash
../../gradlew -p buildSrc test
``

## Tests
The JVM tests cover config validation, URL policy and Android string escaping. Run the commands above before distributing.

## Troubleshooting
- **Parsing failed**: the downloaded GitHub Actions artifact is a ZIP. Extract it before installing the APK.
- **Website does not load**: confirm `websiteUrl` uses HTTPS and the server is reachable.
- **External links**: add trusted hostnames to `allowedHosts` if they should stay inside the app.
- **Signing**: configure the four Android keystore secrets before running the signed release workflow.

See [DOCUMENTATION.md](DOCUMENTATION.md) for full reskinning, signing and Play Store guidance.
