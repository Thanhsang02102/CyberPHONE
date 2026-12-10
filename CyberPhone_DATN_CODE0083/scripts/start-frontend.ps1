$ErrorActionPreference='Stop'
$Root=Split-Path $PSScriptRoot -Parent
$Frontend=Join-Path $Root 'frontend'
if (-not (Get-Command 'node' -ErrorAction SilentlyContinue)) { throw 'Node.js missing (requires Node 22.12+)' }
if (-not (Get-Command 'npm.cmd' -ErrorAction SilentlyContinue)) { throw 'npm missing; install Node.js' }
Push-Location $Frontend
try {
  if (-not (Test-Path 'node_modules/.bin/vite.cmd')) {
    Write-Host 'Installing frontend dependencies using locked versions (npm ci)...'
    & npm.cmd ci --no-audit --no-fund
    if ($LASTEXITCODE -ne 0) { throw 'npm ci failed; check registry network and package-lock' }
  }
  & npm.cmd run dev
  if ($LASTEXITCODE -ne 0) { throw "Vite dev server failed (exit $LASTEXITCODE)" }
} finally { Pop-Location }
