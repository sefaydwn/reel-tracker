import os
from typing import Any

import httpx
from fastapi import FastAPI, Header, HTTPException
from pydantic import BaseModel, Field

app = FastAPI(title="ReelTracker API", version="0.2.0",
              description="Authorized Meta Instagram Business Discovery mediation.")


class SyncRequest(BaseModel):
    usernames: list[str] = Field(min_length=1, max_length=10)


def required_env(name: str) -> str:
    value = os.getenv(name, "").strip()
    if not value:
        raise HTTPException(status_code=503, detail=f"Server configuration missing: {name}")
    return value


@app.get("/health", tags=["operations"])
async def health() -> dict[str, str]:
    return {"status": "ok"}


@app.post("/v1/sync", tags=["instagram"])
async def sync_accounts(request: SyncRequest, x_api_key: str | None = Header(default=None)) -> dict[str, list[dict[str, Any]]]:
    """Read recent Reels from public professional accounts; secrets remain server-side."""
    if not x_api_key or x_api_key != required_env("REELTRACKER_SYNC_API_KEY"):
        raise HTTPException(status_code=401, detail="Invalid sync API key")
    token = required_env("META_ACCESS_TOKEN")
    ig_user_id = required_env("META_IG_USER_ID")
    version = os.getenv("META_GRAPH_API_VERSION", "v27.0").strip()
    endpoint = f"https://graph.facebook.com/{version}/{ig_user_id}"
    reels: list[dict[str, Any]] = []

    async with httpx.AsyncClient(timeout=20.0) as client:
        for raw_username in request.usernames:
            username = raw_username.strip().removeprefix("@").lower()
            if not username or len(username) > 30:
                continue
            params = {
                "fields": (
                    f"business_discovery.username({username})"
                    "{username,media.limit(10){id,caption,media_type,media_product_type,"
                    "permalink,timestamp,media_url}}"
                ),
                "access_token": token,
            }
            response = await client.get(endpoint, params=params)
            if response.is_error:
                raise HTTPException(status_code=502, detail=f"Meta API request failed ({response.status_code}) for @{username}")
            profile = (response.json().get("business_discovery") or {})
            for item in (profile.get("media") or {}).get("data") or []:
                if item.get("media_product_type") != "REELS" or item.get("media_type") != "VIDEO" or not item.get("id"):
                    continue
                reels.append({
                    "media_id": str(item["id"]),
                    "username": profile.get("username", username),
                    "caption": item.get("caption") or "",
                    "permalink": item.get("permalink"),
                    "media_url": item.get("media_url"),
                    "timestamp": item.get("timestamp"),
                })
    return {"reels": reels}
