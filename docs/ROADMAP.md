# Roadmap

## Phase 0 — Repository foundation
- [x] Confirm GitHub repository and write access.
- [x] Add project overview, architecture, and roadmap.
- [x] Add backend health-check skeleton and test.
- [ ] Add Android Gradle project and Compose shell.
- [ ] Add CI checks for backend tests and Android compilation.
- [ ] Keep APK packaging manual/on-demand.

## Phase 1 — Android foundation
- [ ] Compose navigation and account list screen.
- [ ] Room entities/DAO for followed accounts and discovered Reels.
- [ ] Add/remove and enable/disable account tracking.
- [ ] WorkManager scheduling and last-check status.
- [ ] Notification permission flow and new-item notifications.

## Phase 2 — Authorized data integration
- [ ] Confirm the exact Meta API product, supported account types, permissions, and app-review requirements.
- [ ] Implement backend configuration using environment secrets.
- [ ] Implement authorized account/media lookup only.
- [ ] Normalize results and deduplicate by stable media identifier.
- [ ] Show explicit unsupported/inaccessible account states.

## Phase 3 — Permitted media archive
- [ ] Implement save flow only for media with a supported, permitted download mechanism.
- [ ] Use Android MediaStore and handle scoped storage.
- [ ] Track archive state and failures.
- [ ] Add archive browsing and deletion.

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
