# Secure IT Support Ticket Classification and Routing System

Unit 4 prototype source. The backend is Java 21/Spring Boot with SQLite; the private Python 3.12/FastAPI service returns a **fixed mock NETWORK prediction**. There is no trained model or measured classification quality. An agent must choose the final category and team. If the classifier is unavailable or invalid, the accepted ticket remains in `NEEDS_MANUAL_CLASSIFICATION`.

## Unit 6 local interface

After starting the backend and classifier with the setup below, open `http://127.0.0.1:8080/ui/index.html`. The small browser page calls the same protected ticket API used by the REST examples. Enter a configured requester account to create or list tickets; switch to a configured agent account to review a selected ticket and load its audit event. The page itself is public, but ticket data and actions still require API authentication. It does not store credentials in browser storage; clear the fields when finished. Use only synthetic ticket text. This interface is for localhost demonstration, not a production deployment: HTTP Basic credentials and API traffic are not TLS encrypted.

The page links the UI to `POST/GET /api/tickets`, `POST /api/tickets/{id}/review`, and `GET /api/tickets/{id}/audit`. Java persists to SQLite and calls the private FastAPI mock. [Unit 6 integration check](../../Unit%206/evidence/integration-check.json) records a fresh end-to-end synthetic run. Browser visual review and assignment screenshots are still pending.

## Requirements and setup

- Java 21 JDK and Maven 3.6.3+ for local backend build; Python 3.12 for the classifier; Docker Engine with Compose for container startup.
- Copy `.env.example` to `.env` and set unique **local-only** values for every variable. `.env` is ignored by Git. Never use real employee tickets, real credentials in examples, or government ID data.
- For Docker: run `docker compose up --build` from this directory. Only the backend binds to `127.0.0.1:8080`; the classifier has no host port. SQLite is stored in a named volume. Stop with `docker compose down` (which retains the volume).
- For local Python: `python -m venv classifier/.venv`, activate it, then `python -m pip install -r classifier/requirements-dev.txt`. Set `CLASSIFIER_SHARED_TOKEN` in the shell and run `python -m uvicorn src.app:app --app-dir classifier --host 127.0.0.1 --port 8000`.
- For local Java: export the `.env.example` variable names with your own values in the shell, set `CLASSIFIER_URL=http://127.0.0.1:8000`, then run `mvn -f backend/pom.xml spring-boot:run`. The default SQLite file is `backend/data/tickets.db` when Maven uses `backend/` as its working directory; set `APP_DB_PATH` explicitly if needed. Do not commit the database.

The [Unit 6 deployment plan](../../Unit%206/evidence/deployment-plan.md) compares local Compose, native startup and later shared-host options; it lists exact configuration names, a secret-safe Compose validation command, and the unverified container-startup steps. Docker is unavailable in the current workspace, so this plan is not evidence of a running container deployment.

## Tests

Run `python -m pytest classifier/tests -q` after installing Python test requirements. Run `mvn -f backend/pom.xml test` with Java 21/Maven. The Java tests use `target/unit4-test.db` and synthetic values. Docker builds run Maven tests during the backend image build. Results and environment limitations are in [test evidence](docs/unit4/test-and-ci-evidence.md).

## Continuous integration

[GitHub Actions CI](.github/workflows/ci.yml) is configured with separate Java 21/Maven and Python 3.12/pytest jobs for pushes and pull requests on `main` and `development`, plus manual dispatch. Both job commands passed locally. After the 2026-12-06 push, the student reported a **green** Actions run, but its run page and logs have not been independently inspected here. The workflow uses read-only repository permission and contains no deployment step. This is CI, not CD.

## API contract

The backend uses HTTP Basic authentication for this **localhost-only prototype**. Supply requester A/B, agent, and admin usernames/passwords through environment variables. Passwords are hashed in memory at startup; they are not stored in the database. Transport is **not TLS encrypted**. Do not expose the backend or use production credentials.

| Operation | Role | Behavior |
|---|---|---|
| `GET /health` | Public | Minimal process health response |
| `POST /api/tickets` | Requester | `{"subject":"Synthetic VPN issue","description":"Cannot connect"}`; returns 201 and saved ticket |
| `GET /api/tickets` | Requester or agent | Requester sees own tickets; agent sees all prototype tickets |
| `GET /api/tickets/{id}` | Owner requester or agent | Returns sanitized ticket; other requesters and admin receive 403 |
| `POST /api/tickets/{id}/review` | Agent | `{"category":"NETWORK","expectedVersion":1}`; updates final category/team or returns 409 for a stale/already-routed ticket |
| `GET /api/tickets/{id}/audit` | Agent | Returns human review events without ticket text |

Categories: `ACCOUNT_ACCESS`, `SOFTWARE`, `HARDWARE`, `NETWORK`. The fixed mock predicts `NETWORK` for every accepted request and labels itself `MOCK_FIXED_NETWORK` / `mock-v1`. It supplies no confidence value because there is no trained probability model. A successful mock changes the ticket to `PENDING_REVIEW`; classifier failure leaves `NEEDS_MANUAL_CLASSIFICATION`. Neither state assigns a team. Review maps the agent's selected category to a fixed support team and stores an audit event in the same database transaction. The requester's ID comes from authentication, not a client field.

Input subjects are limited to 120 characters and descriptions to 2000; common `password:`, `token=`, API key, and Bearer patterns are masked before storage and inference. Detection is imperfect. Users must not paste passwords or personal data. Error responses use HTTP 400/401/403/404/409 as applicable.

## Scope and limitations

This is an initial local prototype, not a production service. Local Basic authentication uses plaintext HTTP, secrets come from environment variables, and SQLite has limited concurrent-write capacity. The health endpoint checks process availability, not classifier or database readiness. A [Unit 6 sequential mock-flow benchmark](../../Unit%206/evidence/evaluation.md) measured local latency and throughput; it does not establish trained-model quality or concurrent capacity. No ML model, independently inspected remote CI result, TLS, rate limiting, backup/restore verification, container deployment, or LMS submission is claimed. See [architecture requirements](docs/requirements.md) and [Unit 4 audit](docs/unit4/implementation-status.md).
