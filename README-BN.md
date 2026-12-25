# RUDRAJA — Android source project (v0.3.0 MVP)

This is the Android Studio source project for the first RUDRAJA client/finance prototype. It is **not a prebuilt APK**.

## Current functions in this source
- Client records: name, phone, date/time/place of birth, first-seen date and notes.
- Appointment records: client, date/time, fee, remedies/advice and next appointment.
- Finance records: income, expenses and loan principal/profit/due date/paid amount.
- Local SQLite storage on the Android device.

## Important: AI and self-development status
The included `backend/` folder is an initial private OpenAI-backed chat service scaffold. The Android screen in this v0.3.0 source is currently a records/finance MVP and is **not yet connected to that backend**. There is no autonomous self-modifying feature. Future development must use a safe proposal → code generation → sandbox build/test → human approval → signed update flow. Do not allow an AI model to silently rewrite or install its own APK.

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
Records are stored in an app-private SQLite database, but this MVP does not yet encrypt the database or provide encrypted backup/restore, PIN/biometric lock, data export, or cloud sync. Do not enter real sensitive client birth/identity information until those protections are implemented. Uninstalling the app may delete local records.

## Loan calculation
The app stores the principal, the profit/interest amount entered by the user, paid amount and due date. It does not determine legal interest or calculate a rate automatically.

## Cloud backend scaffold
The backend requires Node.js and an OpenAI API key stored as a server environment variable. Never put the API key in the Android APK. Deploy the backend to a trusted HTTPS host before connecting an Android AI chat screen. See `backend/.env.example` and `backend/server.mjs`.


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
