# ReelTracker API

Meta Business Discovery proxy for the Android app. Deploy this service on a trusted HTTPS host; never put the Meta access token in the Android app.

## Required server environment

- `REELTRACKER_SYNC_API_KEY`: long random secret shared with the Android app's sync setting.
- `META_ACCESS_TOKEN`: authorized user access token for your connected Instagram professional account.
- `META_IG_USER_ID`: Instagram professional account ID used as the Business Discovery caller.
- `META_GRAPH_API_VERSION`: optional Graph API version; defaults to `v27.0`.

Run locally with `uvicorn app.main:app --host 0.0.0.0 --port 8000`.

The Android client sends `POST /v1/sync` with `X-API-Key` and up to ten usernames. The service queries Meta Business Discovery and returns only media marked `media_product_type=REELS` and `media_type=VIDEO`.

## Platform constraints

Business Discovery is not a general public-profile scraper. The caller must be an appropriately authorized Instagram professional account and the app/token must have Meta-granted permissions. Target profiles must be eligible public professional accounts; personal and private profiles are unsupported. Meta may require app review/advanced access. API response media URLs may expire and are not guaranteed to be downloadable. The app only queues HTTPS media URLs returned by the authorized integration.

## Android setup

1. Deploy this API behind HTTPS.
2. Set the four environment variables above in the hosting provider's secret manager.
3. In ReelTracker, enter the HTTPS base URL and the same `REELTRACKER_SYNC_API_KEY` under **Otomatik takip bağlantısı**.
4. Tap **Takibi etkinleştir**. WorkManager checks approximately every six hours when Android has network/battery scheduling capacity; tap **Şimdi kontrol et** for a one-off check.

The Android app stores the sync API key in app-private preferences. Use a dedicated high-entropy key and rotate it if the device is compromised. The Meta access token remains server-side.
