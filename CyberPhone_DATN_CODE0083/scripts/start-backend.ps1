[CmdletBinding()]
param(
    [ValidateSet('Dev','Test')][string]$DbMode = 'Dev',
    [switch]$PreflightOnly
)
$ErrorActionPreference = 'Stop'
$Root = Split-Path $PSScriptRoot -Parent
$ExpectedDatabase = if ($DbMode -eq 'Test') { 'Cyberphone_DATN_CODE0083_TEST' } else { 'Cyberphone_DATN_CODE0083' }
$ExpectedPort = if ($DbMode -eq 'Test') { '8081' } else { '8080' }
$ExpectedProfile = if ($DbMode -eq 'Test') { 'local-test' } else { 'local' }
$ConfigName = if ($DbMode -eq 'Test') { 'backend.test.local.env' } else { 'backend.local.env' }
$LocalConfig = Join-Path $Root ('config\' + $ConfigName)

$ScopedEnvironment = @(
    'CYBERPHONE_V36_DB_URL','CYBERPHONE_V36_DB_NAME_EXPECTED','CYBERPHONE_V36_DB_USER','CYBERPHONE_V36_DB_PASSWORD',
    'CYBERPHONE_V36_DB_PASSWORD','CYBERPHONE_V36_JWT_ISSUER','CYBERPHONE_V36_JWT_AUDIENCE',
    'CYBERPHONE_V36_ACCESS_KID','CYBERPHONE_V36_REFRESH_KID',
    'CYBERPHONE_V36_ACCESS_PUBKEY_ABSOLUTE_PATH','CYBERPHONE_V36_REFRESH_PUBKEY_ABSOLUTE_PATH',
    'CYBERPHONE_V36_ACCESS_PRIVATEKEY_ABSOLUTE_PATH','CYBERPHONE_V36_REFRESH_PRIVATEKEY_ABSOLUTE_PATH',
    'CYBERPHONE_V36_TRUSTED_IMAGE_HOSTS','CYBERPHONE_V36_RESET_BASE_URL','CYBERPHONE_V36_MAIL_FROM',
    'CYBERPHONE_V36_CHECKOUT_WRITES_ENABLED','CYBERPHONE_V36_ORDER_CONFIRM_ENABLED',
    'CYBERPHONE_V36_FULFILLMENT_WRITES_ENABLED','CYBERPHONE_V36_STOCK_TRANSITIONS_ENABLED',
    'CYBERPHONE_V36_PAYMENT_REPORT_ENABLED','CYBERPHONE_V36_PAYMENT_RECONCILE_ENABLED',
    'CYBERPHONE_V36_COMMUNITY_WRITES_ENABLED','CYBERPHONE_V36_PAY_BANK_NAME',
    'CYBERPHONE_V36_PAY_ACCOUNT_NUMBER','CYBERPHONE_V36_PAY_ACCOUNT_HOLDER',
    'CYBERPHONE_V36_PAY_QR_IMAGE_URL','CYBERPHONE_V36_PAY_DEMO_MODE',
    'CYBERPHONE_DEV_BOOTSTRAP_ADMIN','CYBERPHONE_DEV_ADMIN_USERNAME',
    'CYBERPHONE_DEV_ADMIN_EMAIL','CYBERPHONE_DEV_ADMIN_PASSWORD',
    'SPRING_DATASOURCE_URL','SPRING_DATASOURCE_USERNAME','SPRING_DATASOURCE_PASSWORD',
    'SPRING_DATASOURCE_HIKARI_JDBC_URL','SPRING_DATASOURCE_HIKARI_USERNAME','SPRING_DATASOURCE_HIKARI_PASSWORD',
    'SPRING_PROFILES_ACTIVE','SPRING_APPLICATION_JSON','SPRING_CONFIG_LOCATION',
    'SPRING_CONFIG_ADDITIONAL_LOCATION','SPRING_CONFIG_IMPORT','SPRING_CONFIG_NAME',
    'SPRING_PROFILES_INCLUDE','SPRING_PROFILES_DEFAULT','SPRING_DATASOURCE_JNDI_NAME','SERVER_PORT'
)
foreach ($name in $ScopedEnvironment) {
    [Environment]::SetEnvironmentVariable($name, $null, 'Process')
}

if (Test-Path -LiteralPath $LocalConfig) {
    $allowed = @(
        'CYBERPHONE_V36_DB_URL','CYBERPHONE_V36_DB_NAME_EXPECTED','CYBERPHONE_V36_DB_USER',
        'CYBERPHONE_V36_DB_PASSWORD','CYBERPHONE_V36_JWT_ISSUER','CYBERPHONE_V36_JWT_AUDIENCE',
        'CYBERPHONE_V36_ACCESS_KID','CYBERPHONE_V36_REFRESH_KID',
        'CYBERPHONE_V36_ACCESS_PUBKEY_ABSOLUTE_PATH',
        'CYBERPHONE_V36_REFRESH_PUBKEY_ABSOLUTE_PATH','CYBERPHONE_V36_TRUSTED_IMAGE_HOSTS',
        'CYBERPHONE_V36_ACCESS_PRIVATEKEY_ABSOLUTE_PATH','CYBERPHONE_V36_REFRESH_PRIVATEKEY_ABSOLUTE_PATH',
        'CYBERPHONE_V36_RESET_BASE_URL','CYBERPHONE_V36_MAIL_FROM',
        'CYBERPHONE_V36_CHECKOUT_WRITES_ENABLED','CYBERPHONE_V36_ORDER_CONFIRM_ENABLED',
        'CYBERPHONE_V36_FULFILLMENT_WRITES_ENABLED','CYBERPHONE_V36_STOCK_TRANSITIONS_ENABLED',
        'CYBERPHONE_V36_PAYMENT_REPORT_ENABLED','CYBERPHONE_V36_PAYMENT_RECONCILE_ENABLED',
        'CYBERPHONE_V36_COMMUNITY_WRITES_ENABLED','CYBERPHONE_V36_PAY_BANK_NAME',
        'CYBERPHONE_V36_PAY_ACCOUNT_NUMBER','CYBERPHONE_V36_PAY_ACCOUNT_HOLDER',
        'CYBERPHONE_V36_PAY_QR_IMAGE_URL','CYBERPHONE_V36_PAY_DEMO_MODE'
    )
    $loaded = @{}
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
        if ($loaded.ContainsKey($name)) { throw "Duplicate local config key at line $lineNumber" }
        $loaded[$name] = $value
    }
} else {
    throw "Configuration is missing: config\$ConfigName. Create this mode-specific file from its .example and fill the local connection/key values; no other mode is substituted."
}
$expectedNameInFile = [string]$loaded['CYBERPHONE_V36_DB_NAME_EXPECTED']
$jdbcUrlInFile = [string]$loaded['CYBERPHONE_V36_DB_URL']
$databaseMatch = [regex]::Match($jdbcUrlInFile, '(?i)(?:^|;)databaseName=([^;]+)')
$jdbcDatabase = if ($databaseMatch.Success) { $databaseMatch.Groups[1].Value.Trim() } else { '' }
if ($expectedNameInFile -cne $ExpectedDatabase -or $jdbcDatabase -cne $ExpectedDatabase) {
    throw "Database configuration mismatch for $DbMode. Both CYBERPHONE_V36_DB_NAME_EXPECTED and JDBC databaseName must be $ExpectedDatabase; startup stopped before preflight."
}

foreach ($name in $loaded.Keys) {
    [Environment]::SetEnvironmentVariable($name,[string]$loaded[$name],'Process')
}
if ($DbMode -eq 'Dev') {
    # Legacy DEV setup stored private paths in .local/ and public paths in its env file.
    foreach ($entry in @(@('CYBERPHONE_V36_ACCESS_PRIVATEKEY_ABSOLUTE_PATH','access-private.pem'),
                         @('CYBERPHONE_V36_REFRESH_PRIVATEKEY_ABSOLUTE_PATH','refresh-private.pem'))) {
        $path = Join-Path $Root ('.local\' + $entry[1])
        if ([string]::IsNullOrWhiteSpace([Environment]::GetEnvironmentVariable($entry[0], 'Process')) -and
            (Test-Path -LiteralPath $path -PathType Leaf)) {
            [Environment]::SetEnvironmentVariable($entry[0], (Resolve-Path -LiteralPath $path).Path,'Process')
        }
    }
}
$env:SPRING_PROFILES_ACTIVE = $ExpectedProfile
$env:SERVER_PORT = $ExpectedPort
$actualExpectedName = [Environment]::GetEnvironmentVariable('CYBERPHONE_V36_DB_NAME_EXPECTED','Process')
if ($actualExpectedName -cne $ExpectedDatabase) { throw "Resolved database mode mismatch for $DbMode; startup stopped." }
Write-Host "Validated $DbMode configuration for $ExpectedDatabase on HTTP port $ExpectedPort (profile $ExpectedProfile)."

$Runner = Join-Path $Root 'backend\tools\run_backend_validation.ps1'
$runnerExit = 0
try {
    if ($PreflightOnly) { & $Runner -Mode Preflight }
    else { & $Runner -Mode Start }
    $runnerExit = $LASTEXITCODE
} finally {
    # Keep the file credentials scoped to this launch only; remove them when
    # preflight exits or when the Spring process is stopped.
    foreach ($name in $ScopedEnvironment) {
        [Environment]::SetEnvironmentVariable($name, $null, 'Process')
    }
}
if ($runnerExit -ne 0) { throw "Backend command failed (exit $runnerExit)" }
