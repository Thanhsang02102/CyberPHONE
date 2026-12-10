$ErrorActionPreference='Stop'
$Root=Split-Path $PSScriptRoot -Parent
$Frontend=Join-Path $Root 'frontend'
$Backend=Join-Path $Root 'backend'
if (-not (Get-Command 'python' -ErrorAction SilentlyContinue)) { throw 'BLOCKED: Python is not installed' }
if (-not (Get-Command 'node' -ErrorAction SilentlyContinue)) { throw 'BLOCKED: Node.js is not installed' }
Push-Location $Root
try {
  & python tests\verify_setup_contract.py
  if ($LASTEXITCODE -ne 0) { throw "Setup contract checks FAILED ($LASTEXITCODE)" }
  & python tests\verify_database_config.py
  if ($LASTEXITCODE -ne 0) { throw "Database isolation checks FAILED ($LASTEXITCODE)" }
  & python tests\verify_namespace.py
  if ($LASTEXITCODE -ne 0) { throw "Backend namespace checks FAILED ($LASTEXITCODE)" }
  & python tests\verify_package.py
  if ($LASTEXITCODE -ne 0) { throw "Package checksum checks FAILED ($LASTEXITCODE)" }
  & node --check frontend\src\services\api.js
  if ($LASTEXITCODE -ne 0) { throw "Frontend adapter syntax check FAILED ($LASTEXITCODE)" }
  & node tests\audit_api_contracts.mjs
  if ($LASTEXITCODE -ne 0) { throw "Frontend/backend contract audit FAILED ($LASTEXITCODE)" }
} finally { Pop-Location }
if (-not (Get-Command 'npm.cmd' -ErrorAction SilentlyContinue)) { throw 'BLOCKED: npm is not installed' }
Push-Location $Frontend
try {
  if (-not (Test-Path 'node_modules/.bin/vite.cmd')) {
    & npm.cmd ci --no-audit --no-fund
    if ($LASTEXITCODE -ne 0) { throw 'BLOCKED: npm ci dependency install failed' }
  }
  & npm.cmd run build
  if ($LASTEXITCODE -ne 0) { throw "Vite build FAILED ($LASTEXITCODE)" }
} finally { Pop-Location }
if (-not (Get-Command 'mvn.cmd' -ErrorAction SilentlyContinue)) {
  throw 'BLOCKED: Maven missing; backend compile/JUnit NOT_RUN'
}
Push-Location $Backend
try {
  & mvn.cmd -B -ntp clean verify
  if ($LASTEXITCODE -ne 0) { throw "Backend Maven tests FAILED ($LASTEXITCODE)" }
} finally { Pop-Location }
Write-Host 'CODE0083 static checks, adapter audit, Vite build and Maven verify: commands finished successfully.'
Write-Host 'Database runtime and HTTP E2E require separate verification.'
