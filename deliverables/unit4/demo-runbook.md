# Unit 4 local demo runbook

_Run in PowerShell from the Git repository root. These commands use only synthetic data. The LMS demo duration and upload rules remain unknown._

## Prerequisites

- Java 21 JDK, Maven 3.10.2, Python 3.12, and the classifier dependencies installed as in the [project README](../../README.md). Docker is not required for this local runbook.
- Copy `.env.example` to ignored `.env`. Fill each variable with a unique local-only value. Use simple values without spaces or quotes for the commands below. Do not print, record, commit, or display the credentials. The `CLASSIFIER_SHARED_TOKEN` value is used by both services.
- Open two PowerShell terminals in this directory. In **each**, load `.env` into the current process:

```powershell
Get-Content .env | ForEach-Object {
    if ($_ -match '^([^#=]+)=(.*)$') {
        [Environment]::SetEnvironmentVariable($matches[1], $matches[2], 'Process')
    }
}
```

## Start the services

In terminal A, start the private classifier on localhost:

```powershell
& '..\..\classifier\.venv\Scripts\python.exe' -m uvicorn src.app:app --app-dir classifier --host 127.0.0.1 --port 8000
```

If your virtual environment is elsewhere, use its Python executable instead. In terminal B, set the shared token and an isolated demo database path, then start Java:

```powershell
$env:CLASSIFIER_TOKEN = $env:CLASSIFIER_SHARED_TOKEN
$env:CLASSIFIER_URL = 'http://127.0.0.1:8000'
$env:SERVER_ADDRESS = '127.0.0.1'
$env:APP_DB_PATH = Join-Path (Get-Location).Path 'backend/data/unit4-demo.db'
& 'C:\Users\AlehYemelyanchyk\Tools\apache-maven-3.10.2\bin\mvn.cmd' -f backend/pom.xml spring-boot:run
```

Wait for Spring Boot startup. Use a **third** PowerShell terminal for requests. Load `.env` there using the same loader above. Do not display the environment variables while recording.

## Demonstrate the ticket lifecycle

Create Authorization headers in the request terminal:

```powershell
function BasicHeader($user, $password) {
    $bytes = [Text.Encoding]::UTF8.GetBytes("${user}:${password}")
    return @{ Authorization = 'Basic ' + [Convert]::ToBase64String($bytes) }
}
$requesterA = BasicHeader $env:APP_REQUESTER_A_USERNAME $env:APP_REQUESTER_A_PASSWORD
$requesterB = BasicHeader $env:APP_REQUESTER_B_USERNAME $env:APP_REQUESTER_B_PASSWORD
$agent = BasicHeader $env:APP_AGENT_USERNAME $env:APP_AGENT_PASSWORD
$base = 'http://127.0.0.1:8080'
```

Create a synthetic ticket. The example `password:` value is invented solely to show masking:

```powershell
$body = @{ subject = 'Synthetic VPN connection issue'; description = 'Cannot connect to VPN. password: DEMO_ONLY_VALUE' } | ConvertTo-Json
$ticket = Invoke-RestMethod -Method Post -Uri "$base/api/tickets" -Headers $requesterA -ContentType 'application/json' -Body $body
$ticket | Select-Object id,status,predictedCategory,predictionMethod,team,version,description
```

With the classifier available, expect `PENDING_REVIEW`, `NETWORK`, `MOCK_FIXED_NETWORK`, no team, and `password:[REDACTED]`. Retrieve the saved ticket, then show denial to a different requester:

```powershell
Invoke-RestMethod -Uri "$base/api/tickets/$($ticket.id)" -Headers $requesterA | Select-Object id,status,predictedCategory,team
try { Invoke-WebRequest -Uri "$base/api/tickets/$($ticket.id)" -Headers $requesterB -UseBasicParsing } catch { "Other requester HTTP status: $([int]$_.Exception.Response.StatusCode)" }
```

Expect 403 for the other requester. As an agent, override the fixed `NETWORK` recommendation and inspect the audit event:

```powershell
$review = @{ category = 'HARDWARE'; expectedVersion = $ticket.version } | ConvertTo-Json
Invoke-RestMethod -Method Post -Uri "$base/api/tickets/$($ticket.id)/review" -Headers $agent -ContentType 'application/json' -Body $review | Select-Object id,status,predictedCategory,finalCategory,team,version
Invoke-RestMethod -Uri "$base/api/tickets/$($ticket.id)/audit" -Headers $agent | Format-List
```

Expect `ROUTED`, final category `HARDWARE`, team `HARDWARE_SUPPORT`, and an audit event retaining the original recommendation and agent decision.

## Demonstrate manual fallback

Stop terminal A with Ctrl+C; keep Java running. Create another synthetic ticket:

```powershell
$fallbackBody = @{ subject = 'Synthetic printer issue'; description = 'Printer is offline' } | ConvertTo-Json
Invoke-RestMethod -Method Post -Uri "$base/api/tickets" -Headers $requesterA -ContentType 'application/json' -Body $fallbackBody | Select-Object id,status,predictedCategory,team
```

Expect `NEEDS_MANUAL_CLASSIFICATION`, no prediction, and no team. The ticket is still saved and can be reviewed by an agent. A timeout requires a separate delayed test service; [existing evidence](../../docs/unit4/test-and-ci-evidence.md) records the previous local timeout check.

## Tests, reset, and stop

Use the recorded [test evidence](../../docs/unit4/test-and-ci-evidence.md) or rerun the suites before recording fresh results:

```powershell
& '..\..\classifier\.venv\Scripts\python.exe' -m pytest classifier/tests -q -p no:cacheprovider
& 'C:\Users\AlehYemelyanchyk\Tools\apache-maven-3.10.2\bin\mvn.cmd' -B -ntp -f backend/pom.xml verify
```

To start with empty demo data next time, set `APP_DB_PATH` to a **new** filename before starting Java. To stop, press Ctrl+C in the Java and classifier terminals. The existing SQLite file remains for inspection; do not delete a database unless you have checked its path and know it contains only synthetic demo data.
