# ReelTracker

ReelTracker is an Android app for keeping a local, organized collection of Instagram Reel links and for saving media files only when a permitted direct media URL is supplied.

## What works in the current Android build

- Save up to 10 Instagram usernames as a **local list**. This does not follow accounts on Instagram or scan their feeds.
- Add Reel links by sharing a Reel from Instagram to ReelTracker, or by pasting a permalink into the app.
- Validate and normalize supported Instagram `/reel/`, `/reels/`, and `/p/` links; remove tracking query parameters.
- Browse saved links, copy them, open them in Instagram/the browser, and delete them.
- Store API-provided Reel records locally in Room, browse their captions and dates, copy captions, and open their original permalinks.
- Queue an authorized HTTPS MP4 media URL through Android DownloadManager into `Movies/ReelTracker`.
- Track queued, completed, and failed downloads.
- Show caption-free new-Reel notifications when a trusted ingestion provider supplies a new Reel and the Android notification permission is granted.
- Schedule background account checks approximately every six hours through WorkManager once a Meta-enabled HTTPS backend is configured.
- Configure the backend URL and a dedicated sync API key in the app; Meta access tokens remain on the backend.
- Run parser unit tests and build a debug APK through GitHub Actions.

## Important Instagram integration limitation

The app now includes a scheduled WorkManager client and a FastAPI Meta Business Discovery adapter. Automatic checks become operational only after the backend is deployed and configured with an authorized Meta access token, caller Instagram professional-account ID, and a sync API key. Business Discovery can return eligible public Business/Creator accounts only; it does not support personal or private accounts and is not unrestricted feed access. Meta app permissions and any required review/advanced access must be granted first.

The app does not ask for Instagram passwords, automate a logged-in browser session, bypass private-account restrictions, evade bot detection, or extract video streams from Instagram webpages. A Reel permalink is a bookmark, not a downloadable video file. The Gallery download action is enabled only for an authorized direct HTTPS media URL supplied by a permitted integration.

## Build

Open the repository in Android Studio or run the GitHub Actions workflow **Android APK**. Build #31 was the last verified artifact before scheduled-sync implementation. The 0.3.0 workflow run validates the new client and uploads a fresh APK. Successful future runs upload an artifact named `reeltracker-debug-apk-<run number>`. The workflow runs Android unit tests before assembling the debug APK. It can also be started manually with `workflow_dispatch`.

## Project layout

- `app/`: Kotlin, Jetpack Compose, Room, Android share receiver and DownloadManager.
- `backend/`: FastAPI Meta Business Discovery adapter; see `backend/README.md` for required server secrets and deployment steps.
- `docs/ARCHITECTURE.md`: component boundaries.
- `docs/ROADMAP.md`: implementation status and external prerequisites.

## Privacy

Saved usernames and shared links remain on the device in app storage. The app does not collect or store Instagram login credentials. Downloaded media is written to the public Movies folder as requested by the user.
