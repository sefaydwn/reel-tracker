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
- APK builds run only on explicit/manual request.

## Phase 2B — Instagram share-to-archive workflow (selected fallback)
- [ ] Accept Instagram Reel URLs through Android Sharesheet (ACTION_SEND / text/plain).
- [ ] Validate and normalize Instagram Reel/post URLs; reject unrelated hosts and malformed links.
- [ ] Create an inbox item with the permalink and source account; do not pretend the video file has been downloaded.
- [ ] Open the Reel in the official Instagram app when available, with browser fallback.
- [ ] Provide a clear manual "Save to gallery" path only when Instagram exposes a permitted download or the user supplies a media file they are entitled to save.
- [ ] Preserve caption copy and source-link actions for archived items.
- [ ] Add Android 13+ notification permission request and user-configurable local reminders.
- [ ] Explain in-app that share-to-archive saves the reference/link; it does not bypass Instagram download restrictions.

## Product decision
The app will not store Instagram passwords, automate private web sessions, scrape authenticated feeds, rotate accounts, or attempt bot-detection evasion. A dedicated Instagram account may be used by the user in the official Instagram app to organize follows, but ReelTracker will not automate that account's session. This keeps the app maintainable and avoids risking the user's Instagram account.

