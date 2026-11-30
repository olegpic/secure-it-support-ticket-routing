# Proposed requirements
FR-01 Authenticate requester, agent and administrator; enforce role and object-level authorization.
FR-02 Validate and persist redacted ticket, return ID and status; reject invalid requests.
FR-03 Classify sanitized text into account access, software, hardware or network; store category, confidence and model version.
FR-04 Authorized agent confirms or corrects category; deterministic category-to-team mapping; preserve prediction and review history.
FR-05 Authorized retrieval, status tracking, auditing and configuration management with least privilege.
FR-06 Accept tickets and allow manual review if classifier fails.
NFR-01 Target p95 <500 ms for end-to-end classification over >=200 local requests.
NFR-02 Target macro-F1 >=0.80 and >=0.10 improvement over keyword baseline.
NFR-03 Document API, clear errors and low-confidence review; evaluate usability through scripted API tasks.
NFR-04 Preserve accepted tickets during classifier failure; test recovery, concurrent review and restore; document SQLite limits.
NFR-05 Target >=80% main application logic test coverage; verify authorization and fix identified high-severity defects; authenticated TLS, restricted database and secrets; retention policy.
All targets remain unverified until tests run.
