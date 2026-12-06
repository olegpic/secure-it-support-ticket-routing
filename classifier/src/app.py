"""Private Unit 4 mock classifier. No model is trained or loaded here."""

import hmac
import os

from fastapi import FastAPI, Header, HTTPException
from pydantic import BaseModel, Field

app = FastAPI(title="Ticket classifier mock", docs_url=None, redoc_url=None)


class PredictionRequest(BaseModel):
    text: str = Field(min_length=1, max_length=2200)


class Prediction(BaseModel):
    category: str
    method: str
    modelVersion: str


@app.get("/health")
def health() -> dict[str, str]:
    return {"status": "UP"}


@app.post("/predict", response_model=Prediction)
def predict(request: PredictionRequest, x_service_token: str | None = Header(default=None)) -> Prediction:
    expected = os.environ.get("CLASSIFIER_SHARED_TOKEN", "")
    if not expected or not x_service_token or not hmac.compare_digest(x_service_token, expected):
        raise HTTPException(status_code=401, detail="Unauthorized")
    if not request.text.strip():
        raise HTTPException(status_code=422, detail="Text is required")
    return Prediction(category="NETWORK", method="MOCK_FIXED_NETWORK", modelVersion="mock-v1")
