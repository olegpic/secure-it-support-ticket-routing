# Unit 4 system demonstration script

_Target about six minutes for the system demonstration (the assignment asks for 5–7 minutes and states a 5–8 minute limit). This script begins after the student's private identity-validation portion of the same ScreenPal recording. Keep identification material out of this file, the repository, and shared screenshots. Use only synthetic tickets and local-only configuration. Rehearse with the [demo runbook](demo-runbook.md). The commands below are operator notes, not spoken text._

## Before recording — terminal 3 preparation

Start Python in terminal 1 and Java in terminal 2 using the [runbook](demo-runbook.md). Open terminal 3 in the Git repository root. Run the following lines **one at a time** before ScreenPal recording begins. They load the ignored `.env` file, prepare the authentication variables, and verify that both services accept the requests needed for the demo. Stop and fix any error before recording. Keep this preparation and all credential values off screen.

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
foreach ($role in @('requesterA','requesterB','agent')) { try { Invoke-RestMethod -Uri "$base/api/tickets" -Headers (Get-Variable -Name $role -ValueOnly) | Out-Null } catch { $preflightOk = $false; $status = if ($_.Exception.Response) { [int]$_.Exception.Response.StatusCode } else { $_.Exception.GetType().Name }; "Java $role preflight failed: $status" } }
try { Invoke-RestMethod -Method Post -Uri 'http://127.0.0.1:8000/predict' -Headers @{ 'X-Service-Token' = $env:CLASSIFIER_SHARED_TOKEN } -ContentType 'application/json' -Body (@{ text = 'Synthetic VPN preflight' } | ConvertTo-Json) | Out-Null } catch { $preflightOk = $false; $status = if ($_.Exception.Response) { [int]$_.Exception.Response.StatusCode } else { $_.Exception.GetType().Name }; "Python classifier preflight failed: $status" }
if ($preflightOk) { 'Demo preflight passed. Use this same terminal for the commands below.' } else { 'Demo preflight FAILED. Fix the reported service before recording.' }
$preflightOk = $true; foreach ($role in @('requesterA','requesterB','agent')) { try { Invoke-RestMethod -Uri "$base/api/tickets" -Headers (Get-Variable -Name $role -ValueOnly) | Out-Null } catch { $preflightOk = $false; $status = if ($_.Exception.Response) { [int]$_.Exception.Response.StatusCode } else { $_.Exception.GetType().Name }; "Java $role preflight failed: $status" } }; try { Invoke-RestMethod -Method Post -Uri 'http://127.0.0.1:8000/predict' -Headers @{ 'X-Service-Token' = $env:CLASSIFIER_SHARED_TOKEN } -ContentType 'application/json' -Body (@{ text = 'Synthetic VPN preflight' } | ConvertTo-Json) | Out-Null } catch { $preflightOk = $false; $status = if ($_.Exception.Response) { [int]$_.Exception.Response.StatusCode } else { $_.Exception.GetType().Name }; "Python classifier preflight failed: $status" }; if ($preflightOk) { 'Demo preflight passed.' } else { 'Demo preflight FAILED. Fix the reported service before recording.' }
foreach ($role in @('requesterA','requesterB','agent')) { try { Invoke-RestMethod -Uri "$base/api/tickets" -Headers (Get-Variable -Name $role -ValueOnly) | Out-Null } catch { $preflightOk = $false; $status = if ($_.Exception.Response) { [int]$_.Exception.Response.StatusCode } else { $_.Exception.GetType().Name }; "Java $role preflight failed: $status" } }
try { Invoke-RestMethod -Method Post -Uri 'http://127.0.0.1:8000/predict' -Headers @{ 'X-Service-Token' = $env:CLASSIFIER_SHARED_TOKEN } -ContentType 'application/json' -Body (@{ text = 'Synthetic VPN preflight' } | ConvertTo-Json) | Out-Null } catch { $preflightOk = $false; $status = if ($_.Exception.Response) { [int]$_.Exception.Response.StatusCode } else { $_.Exception.GetType().Name }; "Python classifier preflight failed: $status" }
if ($preflightOk) { 'Demo preflight passed. Use this same terminal for the commands below.' } else { 'Demo preflight FAILED. Fix the reported service before recording.' }
```

Leave terminal 3 open. During recording, run only the commands under the four aspects below.

_If the preparation reports Java HTTP 401, stop Java and restart it from terminal 2 after loading `.env` there. Java reads the requester and agent credentials at startup. Rerun the single preflight line before recording._

## Aspect 1 of 4 — Project purpose, target users, and main modules (0:00–0:45)

==“My project is a Secure IT Support Ticket Classification and Routing System. It is for employees who submit support requests and support agents who decide where those requests go.==

==The first module is a Java Spring Boot REST API that accepts, stores, and protects tickets.==

==The second is a Python FastAPI classification service.==

==SQLite stores the prototype tickets and review history. The aim is to suggest a category while keeping the final routing decision with a human agent.”==

## Aspect 2 of 4 — Development environment setup (0:45–1:35)

==“I used Java 21 with Maven for the backend and Python 3.12 with FastAPI for classification.==

==The application reads local settings from an ignored `.env` file; I will not show its values.==

==The Java service uses a local SQLite database file.==

==I start the Python service on port 8000 and the Java API on port 8080, both on localhost. These health responses show that both processes are running.”==



```powershell
Invoke-RestMethod -Uri 'http://127.0.0.1:8000/health'
Invoke-RestMethod -Uri "$base/health"
```

## Aspect 3 of 4 — Two core functions (1:35–4:05)

### Core function 1: create and retrieve a ticket (1:35–2:50)

#### Step 1 — Explain the request, run ticket creation, then explain the response

==“I am submitting a synthetic network issue as a requester. The Java API creates the ticket in SQLite, then calls Python for a recommendation.”==

```powershell
$ticket = Invoke-RestMethod -Method Post -Uri "$base/api/tickets" -Headers $requesterA -ContentType 'application/json' -Body (@{ subject = 'Synthetic VPN issue'; description = 'VPN disconnects during a test session' } | ConvertTo-Json); $ticket | Select-Object id,status,predictedCategory,predictionMethod,team,version
```

==“The current classifier is a fixed mock: it always returns `NETWORK` and identifies its method as `MOCK_FIXED_NETWORK`. The response shows `PENDING_REVIEW`; no team is assigned yet.”==

#### Step 2 — Explain retrieval, run it, then show persistence

==“I can retrieve the ticket as its owner. I will also show the local SQLite file where this prototype stores tickets.”==

```powershell
Invoke-RestMethod -Uri "$base/api/tickets/$($ticket.id)" -Headers $requesterA | Select-Object id,status,predictedCategory,team
Get-Item -LiteralPath $dbPath | Select-Object Name,Length,LastWriteTime
```

==“The ticket is still saved and waiting for review. The response still has no assigned team.”==

#### Step 3 — Explain the access rule, try another requester, then show the denial

==“A different requester cannot read it, which is an important access check. I will try the second requester account now.”==

```powershell
try { Invoke-WebRequest -Uri "$base/api/tickets/$($ticket.id)" -Headers $requesterB -UseBasicParsing | Out-Null; 'Unexpected: other requester could read the ticket' } catch { if (-not $_.Exception.Response) { throw }; "Other requester HTTP status: $([int]$_.Exception.Response.StatusCode)" }
```

==“The second requester receives HTTP 403. The API keeps the first requester’s ticket private from this other account.”==

### Core function 2: human review and routing (2:50–4:05)

#### Step 4 — Explain the agent decision, run review, then explain the route

==“Now I switch to an agent account. I choose `HARDWARE` to demonstrate that the agent can override the `NETWORK` suggestion.”==

```powershell
$review = @{ category = 'HARDWARE'; expectedVersion = $ticket.version } | ConvertTo-Json; Invoke-RestMethod -Method Post -Uri "$base/api/tickets/$($ticket.id)/review" -Headers $agent -ContentType 'application/json' -Body $review | Select-Object id,status,predictedCategory,finalCategory,team,version
```

==“After review, the ticket is `ROUTED` to `HARDWARE_SUPPORT`. The original prediction remains visible.”==

#### Step 5 — Explain the audit check, run it, then explain the design decision

==“I will read the audit event to show how the agent’s decision is recorded.”==

```powershell
Invoke-RestMethod -Uri "$base/api/tickets/$($ticket.id)/audit" -Headers $agent | Format-List
```

==“The audit event records the human decision. This follows the design rule that classification supports an agent but never silently assigns a team.”==

## Aspect 4 of 4 — How architecture and design guided implementation (4:05–5:10)

==“The design separates ticket security and persistence in Java from classification in Python. The connection has a timeout. If Python is unavailable, Java still saves the ticket for manual classification with no assigned team. A local outage test and a delayed-service test confirmed that fallback.==

==The Java tests passed three cases, and the Python tests passed four.==

==The GitHub Actions workflow checks both services in separate jobs. We can see green statuses after pushing.”==

## 5:10–6:10 — Limits and next steps

==“This is an initial prototype. The classifier is a fixed mock, so I do not claim model accuracy. Docker Compose is configured. The API uses local Basic authentication over HTTP and is not ready for production.”==


