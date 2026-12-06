# Unit 4 repository audit and prototype plan

_Baseline audited locally: 2026-12-04. The baseline section below describes the state before the 4.2 source change._

## 4.2 update — local two-service MVP verified

Java Spring Boot source, SQLite schema and ticket operations, a private FastAPI fixed mock, REST integration with a finite timeout and manual fallback, JUnit/pytest test source, Docker Compose configuration, and setup instructions have been added. The FastAPI service returns `NETWORK` for every accepted input and identifies itself as `MOCK_FIXED_NETWORK`; it is not a trained classifier. The Java suite passed 3 tests and Python pytest passed 4 tests. The packaged Java JAR and actual FastAPI service completed a local synthetic ticket lifecycle with redaction, a recommendation, agent override and audit. Outage and slow-response fallbacks were observed, and a routed ticket survived a backend restart. See [test evidence](test-and-ci-evidence.md) for exact outcomes. The **local technical MVP is verified for these paths**; Docker, remote CI, trained-model quality and university submissions remain unverified.

## 4.3 update — CI configured locally

A two-job [GitHub Actions workflow](../../.github/workflows/ci.yml) now runs Java 21/Maven `verify` and Python 3.12/pytest on pushes and pull requests for `main` and `development`. Its YAML structure parsed and both corresponding commands passed locally. No remote run or deployment is claimed. See [test and CI evidence](test-and-ci-evidence.md).

**2026-12-06 update:** The student reported pushing `c70a82a` and seeing a green GitHub Actions run. The run page and logs could not be accessed here, so the green result remains student-reported. [Unit 4 demo materials](../../deliverables/unit4/demo-script.md) have been drafted from the verified local flows; no presentation recording or submission has been observed.

## Verified baseline

- Repository: `Unit 3/capstone-project`; working tree was clean on local `main` at `e25fcef` (`merge: integrate system design documentation`). Local `development` was at `d3dc675`. Both matched their local `origin/*` tracking refs at audit time. No network fetch or live GitHub check was performed.
- Local `backup/main` and `backup/development` branches also exist and diverge from the current tracking refs. Preserve them; do not rewrite history to reconcile the old branches.
- Ten tracked files form a design scaffold: `README.md`, `.gitignore`, requirements, Graphviz source and rendered diagram, and placeholder `README.md` files. There is no application source, Maven `pom.xml`, Python dependency manifest, automated test, GitHub Actions workflow, or Docker Compose file.
- `docs/requirements.md` lists FR-01 through FR-06 and NFR-01 through NFR-05 as proposed requirements and unverified targets. `design/architecture.dot` depicts authenticated TLS, a trained model and SQLite, but the repository has no implementation of those components.
- Python 3.12.10 is on `PATH`. `java`, `mvn`, `docker`, and `pytest` were not found on `PATH` in this shell. This does not prove they are absent from the computer.
- No build or test command could validate application behavior: there are no build files or tests to run, and Java/Maven/Docker commands are unavailable in this shell. No local or remote CI result was observed.

## Source requirements and interpretation

The Unit 2 proposal and Unit 3 architecture and technical report in the parent workspace specify Java/Spring Boot for ticket handling and security, a private Python/FastAPI classifier, SQLite, four categories, and mandatory agent confirmation or correction. A valid ticket must survive an unavailable classifier and remain available for manual review. The current repository matches those decisions only as documentation. Project week targets and diagram labels are plans, not achieved metrics or Unit 4 grading criteria. Unit 4 requires an initial working version and a short demonstration; the exact demo rubric and submission details remain unknown.

The source files are present at `Unit 2/Yemelyanchyk_Assignment_02.docx`, `Unit 3/Yemelyanchyk_Unit3_Architecture_and_Version_Control.docx`, `Unit 3/Yemelyanchyk_Unit3_Technical_Report.docx`, and `Unit 3/Unit_03_Forum_Submission.txt` relative to the workspace root. The [workspace source index](../../../../docs/SOURCE_DOCUMENTS.md) records their current locations. Unit 4's supplied requirements are captured in the workspace Unit 4 page and execution brief. The original LMS pages and rubric are not available locally, so their exact current wording cannot be independently checked.

## Smallest reviewable prototype sequence

1. Establish Java 21/Maven and Python 3.12 builds in the existing `backend/` and `classifier/` directories. Add documented local commands and synthetic test data only.
2. Implement authenticated ticket creation and owner-scoped retrieval with validation, recognizable-secret redaction, SQLite persistence, and a `PENDING_REVIEW` status. Derive ownership from the authenticated principal. Test allowed and denied reads.
3. Implement a private FastAPI keyword baseline with an explicit method/version identifier. Connect Java with a bounded timeout and response validation. Save tickets before inference and use `NEEDS_MANUAL_CLASSIFICATION` on failure. Do not describe the baseline as a trained ML model.
4. Implement authorized agent review/override with expected record version, deterministic category-to-team mapping, and an audit event committed with the final decision. Keep the original suggestion separate. Test stale updates and unauthorized review.
5. Add focused JUnit/pytest tests for validation, redaction, authorization, normal prediction, malformed/unavailable classifier, manual fallback and review. Add Docker Compose with the classifier reachable only on the internal network, then GitHub Actions CI. Record exact local results and treat remote CI as unverified until observed.

The first demonstrable lifecycle is: create a synthetic ticket → persist it → show a labeled recommendation or manual fallback → have an authorized agent decide → retrieve the routed ticket and audit event. Trained TF-IDF/logistic regression, performance/F1 targets and production deployment remain later work.

## Commands and outcomes

- `git status --short --branch`, `git branch -avv`, `git log --oneline --decorate -n 15`, `git remote -v`: completed locally; state summarized above.
- `rg --files` and inspection of tracked source/readme/requirements/diagram files: completed; no executable service or tests found.
- `java -version`, `mvn -version`, `docker --version`, `docker compose version`: command-not-found in this shell.
- `python --version`: `Python 3.12.10`.
- No `mvn test`, `pytest`, or Compose run was attempted because there is no application/test/build configuration yet.

## Still unknown

The official Unit 4 rubric, deadlines, separate demo upload requirements, and actual remote GitHub Actions state are not verified. The student must check LMS instructions before submission. No real ticket or government ID data should enter this repository.
