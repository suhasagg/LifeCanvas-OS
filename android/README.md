# LifeCanvas OS for Android

Android application (Java, Android 7.0+, SDK 35) using the existing responsive LifeCanvas web client and the existing FastAPI/LangGraph backend. This is a server-connected WebView application, not a rewrite in Jetpack Compose and not an offline AI runtime.

## Mobile interface screenshots

These are actual screenshots of the running LifeCanvas web application at a phone-sized Chromium viewport (390 px), captured by the existing Playwright screenshot suite. The Android application embeds this same responsive web client. They are **web-client previews, not captures from an installed Android APK**; the native toolbar, system status bar and device-specific behavior are not shown. APK build and Android device verification are pending.

<table>
<tr><td width="50%" valign="top"><img src="screenshots/web-preview/today.png" width="320" alt="Today dashboard"><br><b>Today dashboard</b></td><td width="50%" valign="top"><img src="screenshots/web-preview/concierge.png" width="320" alt="AI concierge"><br><b>AI concierge</b></td></tr>
<tr><td width="50%" valign="top"><img src="screenshots/web-preview/dining.png" width="320" alt="Food and dining"><br><b>Food and dining</b></td><td width="50%" valign="top"><img src="screenshots/web-preview/actions.png" width="320" alt="Action center"><br><b>Action center</b></td></tr>
<tr><td width="50%" valign="top"><img src="screenshots/web-preview/connections.png" width="320" alt="App connections"><br><b>App connections</b></td><td width="50%" valign="top">See the <a href="../docs/GALLERY.md">complete product gallery</a> for additional workflows.</td></tr>
</table>

For authentic Android captures after a successful build, install the APK on a device or emulator, sign in using a test account, navigate to the target screen, and run `adb exec-out screencap -p > android/screenshots/device/today.png` after creating the directory. Review screenshots for personal information before committing. Keep native captures separate from web previews.

## Run the backend

From the repository root:

    docker compose up --build

For the emulator, set LIFECANVAS_ALLOWED_HOSTS=localhost,127.0.0.1,10.0.2.2 before starting Compose. Alternatively configure the equivalent allowed hosts for the Python server. Use the debug app with http://10.0.2.2:8000. For a physical phone or release, deploy at a trusted HTTPS origin with a valid certificate, configure allowed hosts and secure cookies on the backend, and keep provider keys on the server. See ../docs/DEPLOYMENT.md.

## Build

Install JDK 17, Gradle 8.11.1 and Android SDK platform/build tools 35. From the repository root:

    gradle -p android testDebugUnitTest lintDebug assembleDebug
    adb install -r android/app/build/outputs/apk/debug/app-debug.apk

Alternatively open android/ in Android Studio, sync Gradle, and Run on an emulator/device. On launch, tap Server, enter the trusted backend origin, connect, then sign in or register with the existing web UI.

The GitHub Actions Android APK workflow builds, lints and tests the app and uploads the debug APK as an artifact. Download the ZIP from a successful run and extract the APK before installing. Debug APKs are for testing only. For Play distribution, generate a signed release Android App Bundle via Android Studio, select a unique package ID if needed, complete Play Console policy and privacy requirements and test on real devices. No signing keys are stored here.

## Architecture

Android activity / restricted WebView -> selected HTTPS origin -> FastAPI web UI + same-origin APIs -> LangGraph specialists, providers, persistence and approvals.

The existing server owns account sessions, AI runs, source provenance, approvals, community profiles, memory and provider keys. The app does not invent APIs, embed secrets or bypass authorization. External HTTPS links require user confirmation and open outside the WebView. TLS errors are refused; third-party cookies, local file/content access and mixed content are disabled. Local browser data and cookies are cleared on server change. Debug cleartext support is only for development; the configured HTTP origin must be an emulator/loopback host.

## Verification and scope

Included unit tests cover HTTPS validation, origin matching and unsafe URL rejection. Device integration, external handoffs, sign-in, streaming runs, approvals, and accessibility should be smoke-tested against a deployed server. Camera/microphone/geolocation are intentionally not enabled: the current backend explicitly denies these via Permissions-Policy. Video room links may open in an external browser if supplied as HTTPS links. Native push notifications, offline caching, native payments, app links and Play Store release are not implemented. Existing provider integrations still require server credentials.

## Manual smoke test

- Install debug APK; connect to emulator backend and register/sign in.
- Search experiences, run AI concierge, verify live SSE updates.
- Save a plan and propose an action; verify approval remains server-side.
- Follow a provider link; confirm browser opens only after consent.
- Try invalid TLS, an unavailable server, an HTTP public host and a server change; verify errors and session isolation.
- Rotate, background and reopen the app; verify layout and sign-in behavior.
