
# Same command convention as V15: cd backend; .\run-backend.ps1
[CmdletBinding()]
param(
    [ValidateSet('Dev','Test')][string]$DbMode = 'Dev',
    [switch]$PreflightOnly
)
$ErrorActionPreference = 'Stop'
$Root = Split-Path $PSScriptRoot -Parent
$Launcher = Join-Path $Root 'scripts\start-backend.ps1'
if ($PreflightOnly) {
    & $Launcher -DbMode $DbMode -PreflightOnly
} else {
    & $Launcher -DbMode $DbMode
}
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
