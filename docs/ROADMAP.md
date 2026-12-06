# Roadmap

## Phase 0 — Repository foundation
- [x] Confirm GitHub repository and write access.
- [x] Add project overview, architecture, and roadmap.
- [x] Add backend health-check skeleton and test.
- [ ] Add Android Gradle project and Compose shell.
- [ ] Add CI checks for backend tests and Android compilation.
- [x] Enable automatic debug APK builds on relevant pushes to main, while retaining manual workflow dispatch.

## Phase 1 — Android foundation
- [x] Compose account list screen with add/remove controls.
- [x] Room entities/DAO for followed accounts and discovered Reels, including caption and media metadata.
- [x] Add/remove accounts; enforce a maximum of 10 accounts.
- [ ] WorkManager scheduling and last-check status (requires an authorized data provider).
- [x] Notification channel/helper and deduplicated new-Reel notification ingestion (runtime permission prompt still pending).

## Phase 2 — Authorized data integration
- [ ] Confirm the exact Meta API product, supported account types, permissions, and app-review requirements.
- [ ] Implement backend configuration using environment secrets.
- [ ] Implement authorized account/media lookup only.
- [ ] Normalize results and deduplicate by stable media identifier.
- [ ] Show explicit unsupported/inaccessible account states.

## Phase 3 — Permitted media archive
- [x] Implement save flow only for media with a supported, permitted HTTPS download URL.
- [x] Save through Android DownloadManager into the public Movies/ReelTracker folder (Gallery visibility depends on Android media indexing).
- [ ] Track archive state and failures.
- [x] Add in-app Reel archive, detail view, caption copy, Instagram open, and save-to-public-Movies action.

## Phase 4 — Quality
- [ ] Unit and integration tests.
- [ ] Retry/backoff and API quota handling.
- [ ] Battery/network constraints and user-configurable check frequency.
- [ ] Privacy review and release build validation.

## Acceptance criteria
- No Instagram password is requested or stored.
- No private-account or API restriction bypass exists.
- Unsupported accounts are reported honestly.
- Duplicate discoveries do not create duplicate notifications.
- APK build workflow supports push-triggered builds for app/build changes and manual dispatch.

## Phase 2B — Instagram share-to-archive workflow (selected fallback)
- [x] Accept Instagram Reel URLs through Android Sharesheet (ACTION_SEND / text/plain).
- [x] Validate Instagram Reel/post URLs; reject unrelated hosts and malformed links.
- [x] Persist shared Reel permalinks locally and display them in the app inbox; do not pretend the video file has been downloaded.
- [x] Open the Reel permalink through Android ACTION_VIEW (Instagram app if installed, browser fallback).
- [ ] Provide a clear manual "Save to gallery" path only when Instagram exposes a permitted download or the user supplies a media file they are entitled to save.
- [x] Preserve caption copy for API-backed archive items and source-link actions for shared links.
- [x] Add Android 13+ notification permission request. User-configurable reminders remain pending.
- [ ] Explain in-app that share-to-archive saves the reference/link; it does not bypass Instagram download restrictions.

## Product decision
The app will not store Instagram passwords, automate private web sessions, scrape authenticated feeds, rotate accounts, or attempt bot-detection evasion. A dedicated Instagram account may be used by the user in the official Instagram app to organize follows, but ReelTracker will not automate that account's session. This keeps the app maintainable and avoids risking the user's Instagram account.



## Latest implementation status
- Instagram share receiver is registered in the Android manifest.
- Shared Reel URLs are validated, deduplicated in local preferences, and shown in the app.
- Notification permission is requested on Android 13+.
- Notification body no longer contains the Reel caption.
- Room exposes the download queue/archive Flow consumed by the UI.
- Build validation is still pending: recent source commits have not produced a new Actions run in the connected GitHub status response. Do not distribute an APK until CI succeeds.
- The app is not yet a complete automatic account monitor. A permitted, supported data provider is still required for automatic discovery; shared URLs are the currently implemented intake path.
