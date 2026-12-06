# Implementation status

## Delivered in Android MVP

- [x] Kotlin Android app with Jetpack Compose UI.
- [x] Room database for account list and provider-ingested Reel metadata.
- [x] Local list limited to 10 Instagram usernames.
- [x] Instagram Sharesheet receiver for shared Reel/post permalinks.
- [x] Manual permalink entry inside the app.
- [x] URL validation and canonicalization for `/reel/`, `/reels/`, and `/p/`.
- [x] Remove tracking query parameters and tolerate trailing punctuation.
- [x] Local link inbox with copy, open, and delete actions.
- [x] Reel detail screen for provider-ingested items: caption, date, preview when a media URL exists, copy caption, and open original permalink.
- [x] DownloadManager integration for an authorized direct HTTPS media URL.
- [x] Download completion receiver and queued/downloaded/failed states.
- [x] Caption-free notification content.
- [x] Android 13+ runtime notification permission request.
- [x] Unit tests for URL parsing and validation.
- [x] GitHub Actions runs unit tests before building the debug APK.
- [x] README and in-app wording distinguish local storage from API-backed account monitoring.
- [x] WorkManager client schedules network-constrained checks approximately every six hours.
- [x] Android UI accepts an HTTPS backend URL and dedicated sync API key.
- [x] FastAPI backend implements authenticated Meta Business Discovery requests and returns eligible Reel metadata.

## External prerequisites — not implementable from repository code alone

- [ ] Create/configure a Meta developer app and obtain the required permissions/advanced access.
- [ ] Connect an eligible Instagram professional account and provision its access token and Instagram user ID.
- [ ] Deploy the backend over HTTPS and set its secrets as documented in `backend/README.md`.
- [ ] Enter the deployed backend URL and sync API key in the Android app.
- [ ] Verify media URL availability and download rights under Meta's terms and the rights holder's permissions.

Instagram's official APIs do not grant unrestricted access to arbitrary public account feeds. Without the approved Meta app, permissions, and tokens, an automatic monitor cannot be honestly claimed as operational. The app intentionally does not scrape logged-in web sessions, collect passwords, bypass private-account controls, or evade bot detection.

## Current release behavior

The app is a local Reel-link organizer with a scheduled Meta Business Discovery integration path. Once the backend and Meta credentials are configured, WorkManager requests eligible public professional-account Reels approximately every six hours. Until that external setup is complete, the username list remains local and no Instagram data is fetched. Personal/private accounts are not supported.

## Build and validation

- GitHub Actions workflow: `.github/workflows/manual-android-apk.yml`.
- CI executes `gradle --no-daemon testDebugUnitTest assembleDebug`.
- Build #31 is the last verified artifact before the 0.3.0 scheduled-sync changes. Check the latest Android APK workflow run for validation and artifact status. This build includes the manual link-entry UI and the caption-free download-notification cleanup.
- A successful CI build does not replace installation and runtime testing on a physical Android device.
