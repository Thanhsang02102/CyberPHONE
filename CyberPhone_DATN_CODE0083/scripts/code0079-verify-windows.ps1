# CODE0079 on USER Windows 11. Read-only validation/build only; no DB reset/migration writes.
# Prerequisites: JDK21, Maven3.9+, Node22+, npm; SQL Server TEST prepared manually.
# From root: powershell -ExecutionPolicy Bypass -File .\scripts\code0079-verify-windows.ps1
param([switch]$HttpSmoke)
$ErrorActionPreference='Stop'
$Root=Split-Path $PSScriptRoot -Parent
$LogRoot=Join-Path $Root 'code0079-local-evidence'
New-Item -ItemType Directory -Path $LogRoot -Force | Out-Null
$Summary=New-Object 'System.Collections.Generic.List[string]'
function Run-Step([string]$label,[string]$folder,[string]$binary,[string[]]$arguments) {
  Write-Host ("[CODE0079] " + $label) -ForegroundColor Cyan
  $log=Join-Path $LogRoot (($label -replace '[^A-Za-z0-9_-]','_')+'.log')
  if (-not (Get-Command $binary -ErrorAction SilentlyContinue)) {
    "BLOCKED: missing executable $binary" | Set-Content -LiteralPath $log
    $Summary.Add("BLOCKED $label (missing $binary)")
    return
  }
  Push-Location $folder
  try {
    & $binary @arguments *> $log
    $exitCode=$LASTEXITCODE
    if ($exitCode -eq 0) { $Summary.Add("PASS $label") }
    else { $Summary.Add("FAIL $label exit=$exitCode") }
  } catch {
    'BLOCKED/FAIL: external command failed; inspect logs without sharing credentials' | Add-Content -LiteralPath $log
    $Summary.Add("BLOCKED/FAIL $label")
  } finally { Pop-Location }
}
Run-Step 'java_version' $Root 'java' @('-version')
Run-Step 'maven_version' $Root 'mvn' @('--version')
Run-Step 'node_version' $Root 'node' @('--version')
Run-Step 'npm_version' $Root 'npm.cmd' @('--version')
Run-Step 'backend_mvn_clean_test' (Join-Path $Root 'backend') 'mvn' @('clean','test')
Run-Step 'backend_mvn_package' (Join-Path $Root 'backend') 'mvn' @('-DskipTests','package')
Run-Step 'frontend_npm_ci' (Join-Path $Root 'frontend') 'npm.cmd' @('ci')
Run-Step 'frontend_node_tests' (Join-Path $Root 'frontend') 'npm.cmd' @('test')
Run-Step 'frontend_vite_build' (Join-Path $Root 'frontend') 'npm.cmd' @('run','build')
if (Get-Command python -ErrorAction SilentlyContinue) {
  Run-Step 'sql_entity_static_audit' $Root 'python' @('tests/code0079/verify_sql_entity_contract.py')
  if ($HttpSmoke) {
    Write-Host 'HTTP smoke is READ-ONLY and assumes backend already running on localhost:8080.' -ForegroundColor Yellow
    Run-Step 'local_http_smoke' $Root 'python' @('tests/smoke_backend.py','--base','http://localhost:8080')
  }
} else { $Summary.Add('BLOCKED Python static audit / optional HTTP smoke (python missing)') }
$Summary.Add('NOT_RUN: SQL Server TEST migration, JPA startup, transactional E2E and concurrency require separate group verification')
$Summary.Add('PENDING: group G3/G4, PR reviews, UAT and any production flag activation')
$Summary | Set-Content -LiteralPath (Join-Path $LogRoot 'CODE0079_RESULTS.txt') -Encoding UTF8
$Summary | ForEach-Object { Write-Host $_ }
Write-Host 'Logs are in code0079-local-evidence. Review/scrub before sharing.'
if (@($Summary | Where-Object { $_ -match '^(FAIL|BLOCKED)' }).Count -gt 0) { exit 1 }
