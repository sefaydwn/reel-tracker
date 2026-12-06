# ReelTracker

Android application for tracking newly available Reels from public Instagram accounts and organizing permitted video saves.

> **Platform/API limitation:** Instagram's official APIs do not provide unrestricted access to arbitrary public profiles or their Reels feeds. ReelTracker will only use content and account data that Meta's official APIs make available with the required permissions, and will only save media where the applicable platform terms and rights permit it. The project will not collect Instagram passwords, bypass private-account controls, or evade platform restrictions. Automatic downloading from every public account is **not guaranteed**.

## Planned stack

- Android: Kotlin, Jetpack Compose, Room, WorkManager
- Service: Python, FastAPI (only for secure API mediation and scheduled checks where needed)
- Tests: pytest for backend; Android unit/instrumentation tests as modules are added

## Initial capabilities

- Maintain a local list of up to 10 eligible public accounts.
- Check for newly available Reels within platform/API limits.
- Notify the user when new eligible content is detected, including the Reel caption.
- Prevent duplicate archive entries.
- Browse discovered/download-queued Reels, open the original Instagram Reel, copy its caption, and save an authorized video URL to the public Movies folder.
- Save only media that the user is authorized to download.

## Development

The repository is being bootstrapped in small, verifiable steps. Debug APK builds run automatically when Android app sources or build configuration change on `main`; manual workflow dispatch remains available. Each successful run uploads an APK artifact.

See [architecture](docs/ARCHITECTURE.md) and [roadmap](docs/ROADMAP.md).
