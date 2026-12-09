# LifeCanvas OS — Google Play release preparation

Status: release candidate preparation only. No public backend, Play submission, signing key or verified production bundle is supplied. The app is a self-hosted workspace client with local native task drafts, not a hosted consumer AI service.

## Build locally
Use JDK 17, Gradle 8.11.1, Android SDK platform 36 and build tools 35.0.0. Keep the existing application ID `com.lifecanvas.android`. Version code 2 / version 1.0.1 is intended for this release candidate; if a higher code already exists in Play, increase it.

From repository root:
```bash
sdkmanager "platforms;android-36" "build-tools;35.0.0"
printf 'sdk.dir=%s\n' "$ANDROID_HOME" > android/local.properties
gradle -p android :app:lintRelease :app:bundleRelease
```
Without signing variables the AAB is unsigned and is NOT suitable for Play upload. The CI artifact is likewise unsigned.

## Sign using your own upload key
Create a dedicated key outside the repo and keep an encrypted backup. If you already have a Play upload key, reuse it instead. Never commit or share key files/passwords.
```bash
mkdir -p "$HOME/.android-upload-keys"
chmod 700 "$HOME/.android-upload-keys"
keytool -genkeypair -v -keystore "$HOME/.android-upload-keys/lifecanvas.jks" -alias lifecanvas -keyalg RSA -keysize 2048 -validity 10000
export ANDROID_KEYSTORE="$HOME/.android-upload-keys/lifecanvas.jks"
export ANDROID_KEY_ALIAS=lifecanvas
read -rsp 'Keystore password: ' ANDROID_STORE_PASSWORD; echo
read -rsp 'Key password: ' ANDROID_KEY_PASSWORD; echo
export ANDROID_STORE_PASSWORD ANDROID_KEY_PASSWORD
gradle -p android --no-daemon :app:lintRelease :app:bundleRelease
jarsigner -verify android/app/build/outputs/bundle/release/app-release.aab
unset ANDROID_STORE_PASSWORD ANDROID_KEY_PASSWORD ANDROID_KEYSTORE ANDROID_KEY_ALIAS
```
Confirm the bundle is signed with your intended upload certificate. Keep Play App Signing enabled; do not use debug signing. A Play-signed install may require uninstalling the earlier debug APK (which deletes its local data).

## Store listing draft
Name: LifeCanvas OS
Short description: Plan lifestyle activities and tasks with a connected AI workspace.
Description: Native task planning, on-device drafts and access to your compatible self-hosted HTTPS workspace. Live AI features require a configured server and may require external provider credentials. No hosted AI service is included. Do not claim capabilities that have not passed device and server tests.

## Launch gates
- Verify all native screens on Android 8 and Android 16, accessibility, edge-to-edge insets, error handling, TLS and offline behavior; run lint and instrumented tests.
- Follow docs/DEPLOYMENT.md for backend requirements. Do not expose a private or single-workspace server as a public multi-tenant service. Provide a reliable reviewer workspace and credentials via Play App access, not the repository.
- Confirm actual data flows (workspace URL, local drafts, user content, authentication, provider transfers, retention, deletion and security). Publish an accurate privacy policy on an accessible public HTTPS page and complete Data safety. Local drafts can be cleared in the app; server deletion is separate. Document a working account deletion path if accounts can be created.
- If generative AI is available, implement and test in-app reporting of offensive output and relevant content safeguards. If user-generated content is shared, review moderation, reporting and blocking requirements. Do not submit before applicable controls work.
- Prepare a 512px app icon, 1024x500 feature graphic and at least two genuine screenshots. Provide support contact, content rating, target audience, ads declaration and all relevant policy forms.
- Create the app in Play Console, enroll in Play App Signing, upload signed AAB to internal testing, then closed testing if required. New personal accounts generally need at least 12 opted-in testers for 14 consecutive days before requesting production access. Submit for review only after the gates pass.
- Play requirements: https://support.google.com/googleplay/android-developer/answer/11926878 ; https://support.google.com/googleplay/android-developer/answer/14151465
