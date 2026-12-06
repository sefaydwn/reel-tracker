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
- [x] README and in-app wording distinguish a local username list from actual Instagram account monitoring.

## External prerequisites — not implementable from repository code alone

- [ ] Create/configure a Meta developer app and determine the API product, supported account types, permissions, and app-review requirements.
- [ ] Obtain the required authorized access tokens and business/account permissions from the app owner.
- [ ] Implement the provider-specific API adapter and scheduled account checks once the approved API capabilities are known.
- [ ] Verify which returned media URLs are downloadable under Meta's terms and the rights holder's permissions.
- [ ] Configure a production backend host and secret storage if server-side token mediation is required.

Instagram's official APIs do not grant unrestricted access to arbitrary public account feeds. Without the approved Meta app, permissions, and tokens, an automatic monitor cannot be honestly claimed as operational. The app intentionally does not scrape logged-in web sessions, collect passwords, bypass private-account controls, or evade bot detection.

## Current release behavior

The app is a local Reel-link organizer plus a client foundation for permitted provider-fed metadata and direct media downloads. Sharing or pasting a Reel link saves the permalink only; it does not download the video. Adding a username saves it locally only; it does not start background monitoring. Provider-ingested records and new-Reel notifications become active only after a permitted provider is connected.

## Build and validation

- GitHub Actions workflow: `.github/workflows/manual-android-apk.yml`.
- CI executes `gradle --no-daemon testDebugUnitTest assembleDebug`.
- Latest verified app-source build: build #31 for commit `8c8536c`, artifact `reeltracker-debug-apk-31` (10,735,184 bytes; expires 2026-12-20). This build includes the manual link-entry UI and the caption-free download-notification cleanup.
- A successful CI build does not replace installation and runtime testing on a physical Android device.
