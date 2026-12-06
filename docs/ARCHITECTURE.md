# Architecture

## Components

### Android client
- Kotlin + Jetpack Compose for the interface.
- Room for followed-account metadata, discovered media identifiers, and archive state.
- WorkManager for deferrable background checks. Android periodic work has a minimum interval of 15 minutes and is subject to Doze, battery restrictions, and scheduler behavior; it is not an exact-time guarantee.
- Android notifications for newly detected eligible Reels.
- MediaStore / Android-supported storage APIs for user-authorized saves.

### Backend
- Python + FastAPI.
- Holds server-side integration credentials; secrets must not be embedded in the APK.
- Mediates only official, authorized Meta API operations.
- Exposes a narrow client API and health endpoint.
- Does not scrape arbitrary Instagram pages or automate Instagram login.

## Data flow

1. User adds an account identifier to the Android client.
2. Client asks the backend to check that account only if the configured official API product and granted permissions support the requested data.
3. Backend returns normalized metadata for accessible Reels.
4. Client stores stable media identifiers and timestamps in Room.
5. Newly discovered eligible items trigger a notification.
6. A save action is offered only when a permitted media URL or supported download mechanism exists.

## Platform and rights constraints

- Public visibility does not itself grant API access or a right to download/rehost media.
- Meta API products, permissions, app review, account type, and access tokens determine what data can be retrieved.
- No password collection, private-account access bypass, rate-limit evasion, or anti-bot circumvention.
- Respect copyright, creator permissions, Meta terms, and applicable law.
- If the official API cannot expose a target account's Reels, the app must clearly report that limitation rather than silently switching to scraping.

## Reliability and privacy

- Store the minimum account and media metadata required.
- Keep tokens on the backend and protect them with environment-based secret configuration.
- Use idempotent media identifiers to avoid duplicate notifications and saves.
- Background polling is best-effort; expose the last successful check and any API limitation to the user.
- Provide account removal and local archive-management controls.
