from fastapi.testclient import TestClient

from app.main import app

client = TestClient(app)


def test_health_returns_ok() -> None:
    response = client.get("/health")
    assert response.status_code == 200
    assert response.json() == {"status": "ok"}


def test_sync_requires_api_key(monkeypatch) -> None:
    monkeypatch.setenv("REELTRACKER_SYNC_API_KEY", "server-secret")
    response = client.post("/v1/sync", json={"usernames": ["samplecreator"]})
    assert response.status_code == 401


def test_sync_requires_meta_configuration(monkeypatch) -> None:
    monkeypatch.setenv("REELTRACKER_SYNC_API_KEY", "server-secret")
    monkeypatch.delenv("META_ACCESS_TOKEN", raising=False)
    monkeypatch.delenv("META_IG_USER_ID", raising=False)
    response = client.post("/v1/sync", headers={"X-API-Key": "server-secret"},
                           json={"usernames": ["samplecreator"]})
    assert response.status_code == 503
