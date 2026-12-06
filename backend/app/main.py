from fastapi import FastAPI

app = FastAPI(
    title="ReelTracker API",
    version="0.1.0",
    description="Authorized API mediation for the ReelTracker Android client.",
)


@app.get("/health", tags=["operations"])
async def health() -> dict[str, str]:
    """Return a lightweight process health status."""
    return {"status": "ok"}
