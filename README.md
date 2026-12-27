# AR Guardian — Personal Life & Islamic Companion

Native offline-first Android app (Kotlin + Jetpack Compose) built exclusively for personal use.

## Phase 0 Status
- Matte-Black & Metallic-Gold Compose theme
- Original Masjid al-Aqsa profile portrait (`res/drawable/profile_aqsa.jpg`, cropped & placed verbatim)
- 5-tab navigation shell (`Home`, `Notes`, `Library`, `Salah`, `Hub`)
- Zero `INTERNET` permission in `AndroidManifest.xml`
- Automated cloud APK build via GitHub Actions (`.github/workflows/build-apk.yml`)

## How to Build APK (GitHub Actions)
1. Upload all files and folders inside this project directly to the root of your **private** GitHub repository (`AR-Guardian`).
2. Open the **Actions** tab in GitHub.
3. Wait ~3–5 minutes for **Build AR Guardian APK** to turn green.
4. Click the run → scroll to **Artifacts** → download `AR-Guardian-Phase0-Debug-APK`.
5. Unzip and install the `.apk` on your Android phone.
