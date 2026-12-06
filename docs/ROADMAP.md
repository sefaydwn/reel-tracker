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
