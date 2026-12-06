# Unit 4 implementation checks

_Local checks and tool installation attempts: 2026-12-04. The Java backend and actual FastAPI mock were tested together locally. Docker Compose and remote CI remain unverified._

## 4.3 CI configuration and local validation

**Remote update, 2026-12-06:** The student reported a successful push of commit `c70a82a` to `main` and then reported the latest GitHub Actions run as **green**. This environment could not access the Actions page or logs; no run URL, job breakdown, or artifact was independently inspected. The earlier statements below describe the state before that push.

- Added `.github/workflows/ci.yml` for pushes and pull requests targeting `main` or `development`, plus manual dispatch. It has separate Java 21/Maven and Python 3.12/pytest jobs on `ubuntu-24.04`, and workflow token permission `contents: read`. It does not deploy or publish anything.
- The Java job runs `mvn -B -ntp -f backend/pom.xml verify`. The same Maven lifecycle, using the workspace-local dependency cache path required by this restricted shell, completed locally with **3 tests passed, 0 failures/errors/skips, and BUILD SUCCESS** (JAR packaged).
- The Python job installs `classifier/requirements-dev.txt` and runs `python -m pytest classifier/tests -q -p no:cacheprovider`. The same pytest command completed locally with **4 passed, 1 upstream Starlette/HTTPX deprecation warning**. Disabling pytest's cache provider avoided this shell's cache-write warning.
- A temporary Java validator in ignored `backend/target/` parsed the workflow with SnakeYAML 2.4 and confirmed trigger keys `push`, `pull_request`, `workflow_dispatch`, job keys `backend`, `classifier`, and `contents: read`. This checks YAML structure, not the GitHub Actions schema or a runner execution. The initial JShell validator attempt failed because JShell could not write its Windows registry preferences; an initial temporary Java source write also had a UTF-8 BOM rejected by `javac`. The validator was rewritten without a BOM and passed.
- **Remote status:** no commit or push of this workflow was made, and no GitHub Actions run or green check was observed. CI is locally configured, not verified remotely. No CD pipeline or production deployment exists.

## Verified Python and two-service results

- The student installed the requirements into a virtual environment at the workspace root, `classifier/.venv` (outside the nested Git repository). Running that interpreter with `-m pytest classifier/tests -q` from the repository returned **4 passed, 2 warnings** in 0.36 s. The warnings were an upstream Starlette/HTTPX deprecation warning and a pytest cache write denial in this sandbox; neither was a test failure.
- A localhost run used the **actual** `classifier/src/app.py` through Uvicorn and the packaged Java JAR, with a shared token generated only in process memory. A synthetic ticket was created as `PENDING_REVIEW`, with `predictedCategory=NETWORK` and `predictionMethod=MOCK_FIXED_NETWORK`. The recognizable synthetic password value was absent from the returned stored description. Another requester received 403. An agent overrode the category to `HARDWARE`, yielding `HARDWARE_SUPPORT`; the audit retained original `NETWORK` and final `HARDWARE`.
- After stopping FastAPI, another synthetic ticket was accepted as `NEEDS_MANUAL_CLASSIFICATION` with no team. After restarting the Java backend with the same SQLite file, the earlier routed ticket was still retrievable as `ROUTED`. Both services were stopped after the run.
- A separate timeout smoke test used a temporary local HTTP stub delayed by 2 seconds and set `CLASSIFIER_TIMEOUT_MS=200`. Ticket creation returned in 467 ms overall as `NEEDS_MANUAL_CLASSIFICATION`, with no team. This verifies the observed fallback for that configuration and workload; it is not a latency benchmark.

## Verified Java results after Maven became available

- Apache Maven 3.10.2 was unpacked by the student at `C:\Users\AlehYemelyanchyk\Tools\apache-maven-3.10.2`. Running its `bin\mvn.cmd -version` with Temurin JDK 21.0.13.1 succeeded. This Codex shell could not write the user `PATH` registry setting, so commands used the full Maven path and set `JAVA_HOME` for the process.
- `mvn -B -ntp -f backend/pom.xml -Dmaven.repo.local=<workspace>/.m2/repository test`: first compile failed because `InMemoryUserDetailsManager` had the wrong import. After correcting it, the test suite completed with **3 tests, 0 failures, 0 errors, 0 skipped**. A later run after adding a generic validation error handler produced the same passing result. The workspace-local Maven cache is ignored by Git.
- `mvn -B -ntp -f backend/pom.xml -Dmaven.repo.local=<workspace>/.m2/repository -DskipTests package`: **BUILD SUCCESS**; produced `backend/target/ticket-backend-0.1.0.jar`. Tests were deliberately skipped in this packaging command because they had just passed separately.
- Packaged JAR localhost smoke test with an unavailable classifier: `GET /health` returned `UP`; a synthetic ticket was saved as `NEEDS_MANUAL_CLASSIFICATION`; its owner could retrieve it; another requester received 403; an agent routed it to `HARDWARE_SUPPORT`; one audit event was returned. Credentials were generated only in process memory for this run. The JAR process was stopped afterward.
- Packaged JAR localhost integration smoke test with a temporary **Python standard-library HTTP stub**, not the FastAPI service: a synthetic ticket was saved as `PENDING_REVIEW` with `predictedCategory=NETWORK` and `predictionMethod=LOCAL_TEST_STUB`; the synthetic `password:` value was absent from the stored response and the stub rejected any unredacted input; an agent overrode the category to `SOFTWARE`; the audit preserved original `NETWORK` and final `SOFTWARE`. Both temporary processes were stopped afterward. The first stub attempt could not parse Java's chunked request body and left the ticket in manual fallback; the stub was corrected and the test rerun successfully.
- The first packaged-JAR smoke attempt failed because `Start-Process` split an absolute JAR path containing spaces. Re-running from `backend/` with a relative JAR path resolved this test-harness issue.

## Tool installation update

- **Installed and verified:** Eclipse Temurin JDK 21.0.13.1 at `C:\Program Files\Eclipse Adoptium\jdk-21.0.13.10002-hotspot`. Direct `java.exe -version` and `javac.exe -version` succeeded. The current Codex shell inherited an older `PATH`; the installer wrote `JAVA_HOME` and its `bin` path to machine environment settings, so a new terminal should find `java`.
- **Maven available by full path:** WinGet had no `Apache.Maven` package and direct download was blocked, so the student unpacked the official binary ZIP. `mvn.cmd -version`, tests and packaging succeeded. The user-level `PATH` update attempted from this shell failed with `Requested registry access is not allowed`; a new normal terminal can add Maven's `bin` directory to `PATH` if desired.
- **Python dependencies installed outside this sandbox:** Earlier `pip install --target classifier/.deps ...` in the Codex shell could not reach PyPI. The student then used a normal shell to install FastAPI 0.165.1, Uvicorn 0.55.0, HTTPX 0.29.0 and pytest 9.2.0 into the workspace-root virtual environment. That interpreter ran the Python suite and actual service successfully.
- **Docker deferred:** `wsl --status` reported that Windows Subsystem for Linux is not installed. Docker Desktop/Compose was not installed; its setup would require a separate WSL/virtualization step and may require a restart.

The table below records the **initial checks before Maven was unpacked**; the verified Java results above supersede its earlier Maven blocker.

| Command / check | Actual outcome |
|---|---|
| `python --version` | `Python 3.12.10` |
| `Get-Command java,mvn,docker,python,pytest,pip` | `python` and `pip` found; `java`, `mvn`, `docker`, and `pytest` not found on `PATH` |
| `python -m pip show fastapi uvicorn httpx pytest pydantic` | Packages not installed in this interpreter |
| Python `ast.parse` on `classifier/src/app.py` and `classifier/tests/test_app.py` | Both files parsed successfully; this is syntax validation, not test execution |
| Python `xml.etree.ElementTree.parse('backend/pom.xml')` | POM parsed as XML; this does not verify Maven dependencies or Java compilation |
| Python `sqlite3` execution of the two `CREATE TABLE` statements from `TicketRepository.java` in memory | Both schema statements executed; no Java repository behavior was tested |
| `python -m pytest classifier/tests -q` | Failed before collecting tests: `No module named pytest` |
| `mvn -f backend/pom.xml test` | Could not start: `mvn` command not found |
| `docker compose config` | Could not start: `docker` command not found |
| `python -m venv classifier/.venv` | Failed during `ensurepip`: permission denied writing a temporary pip wheel. A partial virtual environment was removed; an inaccessible temporary directory created by this attempt remains ignored under `.temp-work/`. |
| `git diff --check` | No whitespace errors in tracked-file diffs. New files are not covered by this command. |
| Python text-format scan of new Java/Python/XML/Markdown/properties files | No missing final newline or trailing whitespace found |

## What the tests are designed to check

- FastAPI pytest cases cover explicitly labeled fixed mock output, service token acceptance/denial, size/empty input, and fail-closed behavior with no configured token.
- Java JUnit/MockMvc cases cover ticket creation, redaction before stored response and classifier call, owner-versus-other-requester authorization, admin denial, manual fallback review by an agent, non-agent review denial, stale review conflict, audit event, and invalid input.

**Java JUnit: 3 passed. Python pytest: 4 passed with 2 warnings.** Synthetic local requests verified the Java–FastAPI mock flow, outage fallback, review/audit, object authorization, redaction, timeout fallback and persistence across a backend restart. There is no GitHub Actions workflow or observed remote CI run in this 4.2 change. Docker image building, deployment, trained-model quality, high-load behavior and production security remain unverified.

## Required installations / next verification commands

Java 21, Maven 3.10.2, and Python dependencies are available by full path. Docker Engine/Compose remains optional for container startup after WSL is available. To repeat the tests in this workspace, use the full Maven path with a workspace-local Maven cache and the workspace-root virtual environment's Python executable:

```text
<workspace>/classifier/.venv/Scripts/python.exe -m pytest classifier/tests -q
<Maven>/bin/mvn.cmd -B -ntp -f backend/pom.xml -Dmaven.repo.local=<repo>/.m2/repository test
```

Use only synthetic requests and local-only configuration when running the prototype. Record the real results before changing any verification label to passed.
