$ErrorActionPreference = 'Stop'
$Root = Split-Path $PSScriptRoot -Parent
$LocalConfig = Join-Path $Root 'config\backend.local.env'
if (Test-Path -LiteralPath $LocalConfig) {
    $allowed = @(
        'CYBERPHONE_V36_DB_URL','CYBERPHONE_V36_DB_NAME_EXPECTED','CYBERPHONE_V36_DB_USER',
        'CYBERPHONE_V36_DB_PASSWORD','CYBERPHONE_V36_JWT_ISSUER','CYBERPHONE_V36_JWT_AUDIENCE',
        'CYBERPHONE_V36_ACCESS_KID','CYBERPHONE_V36_REFRESH_KID',
        'CYBERPHONE_V36_ACCESS_PUBKEY_ABSOLUTE_PATH',
        'CYBERPHONE_V36_REFRESH_PUBKEY_ABSOLUTE_PATH','CYBERPHONE_V36_TRUSTED_IMAGE_HOSTS',
        'CYBERPHONE_V36_ACCESS_PRIVATEKEY_ABSOLUTE_PATH','CYBERPHONE_V36_REFRESH_PRIVATEKEY_ABSOLUTE_PATH',
        'CYBERPHONE_V36_RESET_BASE_URL','CYBERPHONE_V36_MAIL_FROM'
    )
    $lineNumber = 0
    foreach ($line in [System.IO.File]::ReadAllLines($LocalConfig)) {
        $lineNumber++
        $trimmed = $line.Trim()
        if ($trimmed.Length -eq 0 -or $trimmed.StartsWith('#')) { continue }
        $idx = $line.IndexOf('=')
        if ($idx -le 0) { throw "Malformed local config line $lineNumber (values are not shown)" }
        $name = $line.Substring(0,$idx).Trim()
        $value = $line.Substring($idx+1) # preserve leading/trailing whitespace in SQL password
        if ($allowed -notcontains $name) { throw "Unexpected local config key at line $lineNumber" }
        [Environment]::SetEnvironmentVariable($name,$value,'Process')
    }
} else {
    Write-Host 'No config/backend.local.env; using process environment variables only. From backend, run setup-local.ps1 to create a starter.'
}
# Backward compatibility: CODE0071 config generated only PUBLIC key paths.
# Private RSA keys remain on this machine under ignored .local/, not inside the ZIP.
foreach ($entry in @(@('CYBERPHONE_V36_ACCESS_PRIVATEKEY_ABSOLUTE_PATH','access-private.pem'),
                     @('CYBERPHONE_V36_REFRESH_PRIVATEKEY_ABSOLUTE_PATH','refresh-private.pem'))) {
    $path = Join-Path $Root ('.local\' + $entry[1])
    if ([string]::IsNullOrWhiteSpace([Environment]::GetEnvironmentVariable($entry[0], 'Process')) -and
        (Test-Path -LiteralPath $path -PathType Leaf)) {
        [Environment]::SetEnvironmentVariable($entry[0], (Resolve-Path -LiteralPath $path).Path,'Process')
    }
}
$Runner = Join-Path $Root 'backend\tools\run_backend_validation.ps1'
& $Runner -Mode Start
if ($LASTEXITCODE -ne 0) { throw "Backend command failed (exit $LASTEXITCODE)" }
