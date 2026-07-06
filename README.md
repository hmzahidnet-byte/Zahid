# Mohona SaaS ERP (Android)

Multi-Company SaaS AI ERP system for Mohona Consortium and Mohona Tea & Co., built with Kotlin + Jetpack Compose. Currently runs on mock data (see `app/src/main/java/com/mohona/erp/data/MockRepository.kt`); a real backend and Gemini integration can be wired in later.

## Run Locally

**Prerequisites:** [Android Studio](https://developer.android.com/studio)

1. Open Android Studio
2. Select **Open** and choose the directory containing this project
3. Allow Android Studio to fix any incompatibilities as it imports the project
4. Run the app on an emulator or physical device

## Build an APK without Android Studio

Push to this repo triggers the **Build Android APK** GitHub Actions workflow (`.github/workflows/build.yml`), which produces a downloadable debug APK artifact. See `GITHUB_ACTIONS_SETUP_BN.md` for a step-by-step (Bengali) walkthrough.
