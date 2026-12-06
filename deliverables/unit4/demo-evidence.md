# Unit 4 demo evidence and recording status

_This is a reference to observed local checks, not a claim that a presentation was recorded or submitted. Re-run the [demo runbook](demo-runbook.md) to capture current screen output if required by the LMS._

| Check | Actual local evidence recorded on 2026-12-04 |
|---|---|
| Backend build and tests | Maven `verify`: 3 JUnit/MockMvc tests passed, 0 failed/errors/skipped; JAR packaged |
| Classifier tests | Pytest: 4 passed with one upstream deprecation warning using the workflow command |
| Two-service flow | Actual FastAPI mock and packaged Java JAR: synthetic ticket `PENDING_REVIEW`, `NETWORK`, `MOCK_FIXED_NETWORK`; agent override to `HARDWARE_SUPPORT`; audit retained original/final categories |
| Safety | Synthetic recognizable password removed from stored response; another requester received 403; stopping FastAPI led to `NEEDS_MANUAL_CLASSIFICATION` with no team |
| Persistence | Routed ticket retrievable after restarting Java against the same SQLite file |
| Timeout | Separate delayed localhost stub, 200 ms classifier timeout: accepted ticket saved for manual review in 467 ms overall; this is not a latency benchmark |

The exact commands, test warnings, and caveats are in [test-and-ci-evidence.md](../../docs/unit4/test-and-ci-evidence.md). The student reported that the GitHub Actions run after the 2026-12-06 push was **green**; this environment could not open its run page or logs, so the result is student-reported rather than independently inspected. No Docker run, trained-model result, presentation recording, or LMS submission is claimed here.
