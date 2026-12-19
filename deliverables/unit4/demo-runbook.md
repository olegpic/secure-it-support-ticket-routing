# Unit 4 local demo runbook

_Run in PowerShell from the Git repository root. These commands use only synthetic data. The recorded demonstration uses the short commands in the [demo script](demo-script.md)._

## Prerequisites

- Java 21 JDK, Maven 3.10.2, Python 3.12, and the classifier dependencies installed as in the [project README](../../README.md). Docker is not required for this local runbook.
- Copy `.env.example` to ignored `.env`. Fill each variable with a unique local-only value. Use simple values without spaces or quotes for the commands below. Do not print, record, commit, or display the credentials. The `CLASSIFIER_SHARED_TOKEN` value is used by both services.
- Open two PowerShell terminals in this directory. In **each**, load `.env` into the current process:

```powershell
Get-Content .env | ForEach-Object { if ($_ -match '^([^#=]+)=(.*)$') { [Environment]::SetEnvironmentVariable($matches[1], $matches[2], 'Process') } }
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

Wait for Spring Boot startup. Before recording, open a **third** PowerShell terminal in the repository root. Paste these preparation lines there, one at a time. They are the contents of the former prep script written as direct terminal commands, so PowerShell does not need permission to run a `.ps1` file:

```powershell
$demoRoot = (Get-Location).Path
if (-not (Test-Path -LiteralPath '.env')) { throw 'Open the Git repository root and create the ignored .env file first' }
Get-Content -LiteralPath '.env' | ForEach-Object { if ($_ -match '^([^#=]+)=(.*)$') { [Environment]::SetEnvironmentVariable($matches[1], $matches[2], 'Process') } }
foreach ($name in @('CLASSIFIER_SHARED_TOKEN','APP_REQUESTER_A_USERNAME','APP_REQUESTER_A_PASSWORD','APP_REQUESTER_B_USERNAME','APP_REQUESTER_B_PASSWORD','APP_AGENT_USERNAME','APP_AGENT_PASSWORD')) { if ([string]::IsNullOrWhiteSpace([Environment]::GetEnvironmentVariable($name, 'Process'))) { throw "Missing local setting: $name" } }
$base = 'http://127.0.0.1:8080'
$dbPath = Join-Path $demoRoot 'backend/data/unit4-demo.db'
$workflowPath = Join-Path $demoRoot '.github/workflows/ci.yml'
$requesterA = @{ Authorization = 'Basic ' + [Convert]::ToBase64String([Text.Encoding]::UTF8.GetBytes("$($env:APP_REQUESTER_A_USERNAME):$($env:APP_REQUESTER_A_PASSWORD)")) }
$requesterB = @{ Authorization = 'Basic ' + [Convert]::ToBase64String([Text.Encoding]::UTF8.GetBytes("$($env:APP_REQUESTER_B_USERNAME):$($env:APP_REQUESTER_B_PASSWORD)")) }
$agent = @{ Authorization = 'Basic ' + [Convert]::ToBase64String([Text.Encoding]::UTF8.GetBytes("$($env:APP_AGENT_USERNAME):$($env:APP_AGENT_PASSWORD)")) }
$ticket = $null
$preflightOk = $true; foreach ($role in @('requesterA','requesterB','agent')) { try { Invoke-RestMethod -Uri "$base/api/tickets" -Headers (Get-Variable -Name $role -ValueOnly) | Out-Null } catch { $preflightOk = $false; $status = if ($_.Exception.Response) { [int]$_.Exception.Response.StatusCode } else { $_.Exception.GetType().Name }; "Java $role preflight failed: $status" } }; try { Invoke-RestMethod -Method Post -Uri 'http://127.0.0.1:8000/predict' -Headers @{ 'X-Service-Token' = $env:CLASSIFIER_SHARED_TOKEN } -ContentType 'application/json' -Body (@{ text = 'Synthetic VPN preflight' } | ConvertTo-Json) | Out-Null } catch { $preflightOk = $false; $status = if ($_.Exception.Response) { [int]$_.Exception.Response.StatusCode } else { $_.Exception.GetType().Name }; "Python classifier preflight failed: $status" }; if ($preflightOk) { 'Demo preflight passed.' } else { 'Demo preflight FAILED. Fix the reported service before recording.' }
```

The lines load local settings without displaying them, prepare authorization variables, and check that authenticated requests to Java and Python work. Wait for `Demo preflight passed` before recording. If all Java accounts return HTTP 401 while Python succeeds, stop the running Java process and restart it from terminal B after loading `.env` there; Java creates its users when it starts. Then rerun the single preflight line in terminal 3. Use this same terminal for the commands below. Do not display `.env` values, credentials, tokens, or authorization headers while recording.

## Demonstrate the ticket lifecycle

During recording, use these direct, one-line commands in terminal 3. Each command has spoken context beside it in the [demo script](demo-script.md):

```powershell
Invoke-RestMethod -Uri 'http://127.0.0.1:8000/health'
Invoke-RestMethod -Uri "$base/health"
$ticket = Invoke-RestMethod -Method Post -Uri "$base/api/tickets" -Headers $requesterA -ContentType 'application/json' -Body (@{ subject = 'Synthetic VPN issue'; description = 'VPN disconnects during a test session' } | ConvertTo-Json); $ticket | Select-Object id,status,predictedCategory,predictionMethod,team,version
Invoke-RestMethod -Uri "$base/api/tickets/$($ticket.id)" -Headers $requesterA | Select-Object id,status,predictedCategory,team
Get-Item -LiteralPath $dbPath | Select-Object Name,Length,LastWriteTime
try { Invoke-WebRequest -Uri "$base/api/tickets/$($ticket.id)" -Headers $requesterB -UseBasicParsing | Out-Null; 'Unexpected: other requester could read the ticket' } catch { if (-not $_.Exception.Response) { throw }; "Other requester HTTP status: $([int]$_.Exception.Response.StatusCode)" }
$review = @{ category = 'HARDWARE'; expectedVersion = $ticket.version } | ConvertTo-Json; Invoke-RestMethod -Method Post -Uri "$base/api/tickets/$($ticket.id)/review" -Headers $agent -ContentType 'application/json' -Body $review | Select-Object id,status,predictedCategory,finalCategory,team,version
Invoke-RestMethod -Uri "$base/api/tickets/$($ticket.id)/audit" -Headers $agent | Format-List
Get-Content -LiteralPath $workflowPath | Select-Object -First 50
```

With the classifier available, expect `PENDING_REVIEW`, `NETWORK`, `MOCK_FIXED_NETWORK`, and no assigned team after ticket creation. Expect HTTP 403 for the other requester. The agent review should show `ROUTED`, final category `HARDWARE`, and team `HARDWARE_SUPPORT`. The audit request displays the recorded review event. Describe the actual output if it differs.

## Demonstrate manual fallback

Stop terminal A with Ctrl+C; keep Java running. Create another synthetic ticket:

```powershell
Invoke-RestMethod -Method Post -Uri "$base/api/tickets" -Headers $requesterA -ContentType 'application/json' -Body (@{ subject = 'Synthetic printer issue'; description = 'Printer is offline' } | ConvertTo-Json) | Select-Object id,status,predictedCategory,team
```

Expect `NEEDS_MANUAL_CLASSIFICATION`, no prediction, and no team. The ticket is still saved and can be reviewed by an agent. A timeout requires a separate delayed test service; [existing evidence](../../docs/unit4/test-and-ci-evidence.md) records the previous local timeout check.

## Tests, reset, and stop

Use the recorded [test evidence](../../docs/unit4/test-and-ci-evidence.md) or rerun the suites before recording fresh results:

```powershell
& '..\..\classifier\.venv\Scripts\python.exe' -m pytest classifier/tests -q -p no:cacheprovider
& 'C:\Users\AlehYemelyanchyk\Tools\apache-maven-3.10.2\bin\mvn.cmd' -B -ntp -f backend/pom.xml verify
```

To start with empty demo data next time, set `APP_DB_PATH` to a **new** filename before starting Java. To stop, press Ctrl+C in the Java and classifier terminals. The existing SQLite file remains for inspection; do not delete a database unless you have checked its path and know it contains only synthetic demo data.
