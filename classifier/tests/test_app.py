import sys
from pathlib import Path
from secrets import token_urlsafe

from fastapi.testclient import TestClient

sys.path.insert(0, str(Path(__file__).resolve().parents[1] / "src"))
from app import app  # noqa: E402

client = TestClient(app)


def test_mock_prediction_is_explicit(monkeypatch):
    token = token_urlsafe(24)
    monkeypatch.setenv("CLASSIFIER_SHARED_TOKEN", token)
    result = client.post(
        "/predict",
        headers={"X-Service-Token": token},
        json={"text": "Synthetic VPN problem"},
    )
    assert result.status_code == 200
    assert result.json() == {
        "category": "NETWORK", "method": "MOCK_FIXED_NETWORK", "modelVersion": "mock-v1"
    }


def test_rejects_missing_or_wrong_service_token(monkeypatch):
    monkeypatch.setenv("CLASSIFIER_SHARED_TOKEN", token_urlsafe(24))
    for headers in ({}, {"X-Service-Token": "wrong"}):
        assert client.post("/predict", headers=headers, json={"text": "synthetic"}).status_code == 401


def test_rejects_empty_or_oversized_text(monkeypatch):
    token = token_urlsafe(24)
    monkeypatch.setenv("CLASSIFIER_SHARED_TOKEN", token)
    headers = {"X-Service-Token": token}
    for text in ("", " " * 2, "x" * 2201):
        assert client.post("/predict", headers=headers, json={"text": text}).status_code == 422


def test_no_configured_token_fails_closed(monkeypatch):
    monkeypatch.delenv("CLASSIFIER_SHARED_TOKEN", raising=False)
    assert client.post("/predict", headers={"X-Service-Token": "anything"}, json={"text": "synthetic"}).status_code == 401
