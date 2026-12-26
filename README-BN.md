# RUDRAJA — Android source project (v0.3.0 MVP)

This is the Android Studio source project for the first RUDRAJA client/finance prototype. It is **not a prebuilt APK**.

## Current functions in this source
- Client records: name, phone, date/time/place of birth, first-seen date and notes.
- Appointment records: client, date/time, fee, remedies/advice and next appointment.
- Finance records: income, expenses and loan principal/profit/due date/paid amount.
- Local SQLite storage on the Android device.

## AI Brain status
The repository includes the Advanced AI Brain backend endpoint `POST /v1/brain/chat`, Bengali/English language handling, multi-turn message validation (up to 20 messages), and an approval-gated module registry. The Android Chat screen is connected in source to this endpoint and currently sends the conversation held in the open screen. Chat history is not yet persisted across app restarts. Backend deployment/API availability and live end-to-end response still require verification. The app must never silently rewrite or install its own APK; code changes require a proposal, tests, review and user approval.

## Build an APK on a computer
1. Install Android Studio on a Windows, macOS or Linux computer.
2. Install Android SDK Platform 35 and JDK 17 from Android Studio's SDK Manager.
3. Extract this ZIP. In Android Studio choose **Open** and select the `rudraja-android` folder (the folder containing `settings.gradle.kts`).
4. Wait for Gradle Sync. If Android Studio asks to install missing SDK components, accept.
5. Select **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
6. Android Studio will show the generated APK location, normally `app/build/outputs/apk/debug/app-debug.apk`.
7. Copy that APK to the Lenovo Android tablet and open it. Allow installation from that file manager/browser when Android asks.

## Device compatibility
- Minimum Android version: Android 8.0 (API 26).
- Target SDK: 35.
- 8 GB RAM is sufficient for this lightweight local prototype.
- The APK is not tied to a specific Lenovo model; it should run on compatible Android devices.

## Data and privacy warning
A six-digit PIN gate and encrypted database backup/restore flow are present in the current source. However, the live SQLite database itself is not yet protected by verified SQLCipher encryption, and PIN/biometric lifecycle, backup atomicity, access control and consent enforcement still need independent security review and device testing. Do not store real sensitive client, medical, psychology, payment or identity information; use demo/test data only. Uninstalling the app may delete local records.

## Loan calculation
The app stores the principal, the profit/interest amount entered by the user, paid amount and due date. It does not determine legal interest or calculate a rate automatically.

## Backend and API
The backend source is in the repository root (`server.mjs` and the related `.mjs` engines), not in a `backend/` subfolder. It requires Node.js and an OpenAI API key stored only as a server environment variable. Never put the API key in the Android APK or Git history. The Android source contains an HTTPS API endpoint configuration, but current service availability has not been confirmed. Cloud/server provisioning is deferred in the current local-first development phase. Check the backend deployment and environment secrets before expecting live AI responses.


## Automatic APK build with GitHub Actions

This repository includes `.github/workflows/build-apk.yml`.

1. Create a private GitHub repository.
2. Upload/push the contents of this project to the repository (the folder containing `app/`, `build.gradle.kts`, and `settings.gradle.kts`).
3. Open the repository's **Actions** tab and select **Build RUDRAJA APK**.
4. Choose **Run workflow**. A push to `main` that changes app/build files also starts a build.
5. When the run is green, open the run, scroll to **Artifacts**, and download `RUDRAJA-AI-debug-apk`.
6. Extract the ZIP artifact and install `app-debug.apk` on your Android tablet. Android may ask you to allow installation from that browser/file manager.

This workflow creates a **debug-signed APK for testing**, not a Play Store release. It does not require an API key to compile. The app's AI service still needs a deployed HTTPS backend and its server-side API credentials before cloud AI chat can work. Do not put an OpenAI API key in the Android app or commit it to GitHub.

For a production release, configure a private signing keystore and GitHub Actions secrets, then add a separate release-signing workflow. Keep the keystore and passwords private.


## AI Organisation registry (initial foundation)

The backend exposes `GET /v1/agents/organisation` with ten planned specialist departments and explicit connection/capability status. `POST /v1/agents/tasks/validate` validates a proposed department task but does not assign or execute it. The owner-visible task queue, real specialist model/tool connections, reporting history, cost telemetry and approval/audit UI remain **PENDING**. See `docs/RUDRAJA-AI-ORGANISATION-GOVERNANCE-BN.md`.
