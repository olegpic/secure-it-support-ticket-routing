# Unit 4 initial prototype demonstration script

_Adapt to the actual LMS duration and instructions before recording. Use only synthetic tickets and local-only credentials._

## Opening

“My capstone is a Secure IT Support Ticket Classification and Routing System. Its purpose is to help triage support requests while keeping the final routing decision with a human agent. This Unit 4 demonstration shows an initial local prototype, not a trained classifier or production deployment.”

## Architecture and working flow

“The Java 21 Spring Boot service accepts and stores tickets in SQLite. A private Python FastAPI service returns a fixed `NETWORK` recommendation, explicitly labeled `MOCK_FIXED_NETWORK`. The Java service contacts it with a bounded timeout. I will create a synthetic ticket as a requester, show its saved recommendation and `PENDING_REVIEW` status, then review it as an agent. The ticket receives a support team only after that review.”

_Perform the requests in [demo-runbook.md](demo-runbook.md). Show the live ticket ID, sanitized text, method label, version, final team, and audit event._

## Safety behavior

“A second requester cannot read this ticket. The stored description masks a recognizable synthetic credential. If I stop the classifier and submit another synthetic ticket, the Java service still saves it for manual classification with no assigned team. A delayed-classifier check previously showed the same safe fallback when the configured timeout elapsed.”

_Show the live denied read and, if time allows, the classifier-outage ticket. Do not show private environment values._

## Evidence and limits

“The local Maven `verify` run passed three Java tests and packaged the application. Pytest passed four Python tests. A local two-service synthetic flow verified review, audit, access denial, redaction, fallback, and persistence after restart. The GitHub Actions workflow has Java and Python jobs; I will state its remote result only after checking the actual Actions run. Docker Compose is configured but was not run here because Docker is unavailable. The classifier is a fixed mock, so I have no trained-model accuracy or performance claim.”

## Closing

“My next engineering step is to validate the GitHub Actions run and make the demo repeatable in a container environment. Later work includes a trained classifier with measured quality and stronger production security. The review gate and manual fallback will remain part of the design.”
