
[CmdletBinding()]
param(
    [switch]$Reconfigure
)

$ErrorActionPreference = 'Stop'

$folder = Join-Path $PSScriptRoot 'config'
$target = Join-Path $folder 'application-local.properties'

New-Item -ItemType Directory -Force -Path $folder | Out-Null

$exists = Test-Path -LiteralPath $target

if ($exists -and -not $Reconfigure) {
    Write-Host "Da co file cau hinh: $target" -ForegroundColor Yellow
    Write-Host "Su dung .\setup-local.ps1 -Reconfigure de cau hinh lai."
    exit 0
}

$oldLines = @()

if ($exists) {
    $oldLines = [System.IO.File]::ReadAllLines($target)

    Write-Host "CHE DO CAU HINH LAI BACKEND" -ForegroundColor Cyan
    Write-Host "Cau hinh cu chi bi ghi de sau khi nhap thanh cong."
} else {
    Write-Host "CHE DO CAU HINH BACKEND LAN DAU" -ForegroundColor Cyan
}

function Escape-Properties([string]$v) {
    return $v.Replace('\', '\\').
        Replace(':', '\:').
        Replace('=', '\=').
        Replace('#', '\#').
        Replace('!', '\!').
        Replace(' ', '\ ').
        Replace("`t", '\t').
        Replace("`r", '\r').
        Replace("`n", '\n').
        Replace("`f", '\f')
}

function Get-Old([string]$key, [string]$default = '') {
    $pattern = '^\s*' + [regex]::Escape($key) + '\s*[=:]\s*(.*)$'
    $result = $default

    foreach ($line in $oldLines) {
        if ($line -cmatch $pattern) {
            $result = [regex]::Replace(
                $Matches[1],
                '\\(u[0-9a-fA-F]{4}|.)',
                {
                    param($m)

                    $v = $m.Groups[1].Value

                    switch -CaseSensitive ($v) {
                        't' { return "`t" }
                        'r' { return "`r" }
                        'n' { return "`n" }
                        'f' { return "`f" }

                        default {
                            if ($v -match '^u[0-9a-fA-F]{4}$') {
                                return [string][char][Convert]::ToInt32(
                                    $v.Substring(1), 16
                                )
                            }

                            return $v
                        }
                    }
                }
            )
        }
    }

    return $result
}

function Read-Value([string]$label, [string]$default) {
    $value = Read-Host "$label [$default]"

    if ([string]::IsNullOrWhiteSpace($value)) {
        return $default
    }

    return $value.Trim()
}

function Read-Secret([string]$label) {
    $secure = Read-Host $label -AsSecureString

    try {
        return [System.Net.NetworkCredential]::new(
            '', $secure
        ).Password
    } finally {
        $secure.Dispose()
    }
}

function Read-Bool([string]$label, [string]$default) {
    do {
        $value = Read-Value $label $default
        $value = $value.ToLowerInvariant()

        if ($value -notin @('true', 'false')) {
            Write-Host "Chi duoc nhap true hoac false." -ForegroundColor Yellow
        }
    } until ($value -in @('true', 'false'))

    return $value
}

function New-JwtSecret {
    $randomBytes = New-Object byte[] 48
    $rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()

    try {
        $rng.GetBytes($randomBytes)
    } finally {
        $rng.Dispose()
    }

    return [Convert]::ToBase64String($randomBytes)
}

Write-Host ""
Write-Host "========== 1. DATABASE ==========" -ForegroundColor Cyan

$defaultUrl = Get-Old 'spring.datasource.url' 'jdbc:sqlserver://localhost:1433;databaseName=CyberPhoneDB;encrypt=true;trustServerCertificate=true'

$dbUrl = Read-Value 'SQL Server JDBC URL' $defaultUrl

if ($dbUrl -notmatch '^jdbc:sqlserver://') {
    throw 'JDBC URL khong hop le.'
}

$login = Read-Value 'SQL Server username' (
    Get-Old 'spring.datasource.username' 'sa'
)

$passwordPlain = Read-Secret 'SQL Server password (Enter de giu mat khau cu)'

if (-not $passwordPlain) {
    $passwordPlain = Get-Old 'spring.datasource.password'
}

if (-not $passwordPlain) {
    throw 'SQL Server password khong duoc de trong.'
}

Write-Host ""
Write-Host "========== 2. JWT ==========" -ForegroundColor Cyan

$oldJwt = Get-Old 'cyberphone.jwt-secret-base64'

if ($oldJwt) {
    Write-Host "K - Giu JWT hien tai"
    Write-Host "G - Tao JWT moi tu dong"
    Write-Host "N - Nhap JWT moi thu cong"

    $jwtOption = Read-Value 'Lua chon' 'K'
} else {
    Write-Host "G - Tao JWT moi tu dong"
    Write-Host "N - Nhap JWT moi thu cong"

    $jwtOption = Read-Value 'Lua chon' 'G'
}

switch ($jwtOption.ToUpperInvariant()) {
    'K' {
        if (-not $oldJwt) {
            throw 'Khong tim thay JWT cu.'
        }

        $jwt = $oldJwt
    }

    'G' {
        $jwt = New-JwtSecret
    }

    'N' {
        $jwt = Read-Secret 'Nhap JWT Secret Base64 moi'
    }

    default {
        throw 'Lua chon JWT khong hop le.'
    }
}

try {
    $jwtBytes = [Convert]::FromBase64String($jwt)
} catch {
    throw 'JWT Secret phai dung dinh dang Base64.'
}

if ($jwtBytes.Length -lt 32) {
    throw 'JWT Secret phai co it nhat 32 byte sau khi giai ma.'
}

Write-Host ""
Write-Host "========== 3. BACKEND ==========" -ForegroundColor Cyan

$profile = Read-Value 'Spring profile' (
    Get-Old 'spring.profiles.active' 'dev'
)

$resetDemo = Read-Bool 'Cho phep reset du lieu demo' 'false'

if ($resetDemo -eq 'true') {
    Write-Warning "Ban dang bat chuc nang reset du lieu demo."
}

Write-Host ""
Write-Host "========== 4. THANH TOAN ==========" -ForegroundColor Cyan

$bankName = Read-Value 'Ten ngan hang' (
    Get-Old 'cyberphone.bank-name' 'NGAN HANG DEMO - KHONG CHUYEN TIEN'
)

$bankAccount = Read-Value 'So tai khoan' (
    Get-Old 'cyberphone.bank-account' 'DEMO-NOT-PAYABLE'
)

$bankOwner = Read-Value 'Chu tai khoan' (
    Get-Old 'cyberphone.bank-owner' 'CYBERPHONE DEMO - KHONG NHAN TIEN'
)

$paymentQrUrl = Read-Value 'Duong dan Payment QR' (
    Get-Old 'cyberphone.payment-qr-url' '/payment-qr-demo.svg'
)

$properties = [ordered]@{
    'spring.datasource.url' = $dbUrl
    'spring.datasource.username' = $login
    'spring.datasource.password' = $passwordPlain
    'cyberphone.jwt-secret-base64' = $jwt
    'spring.profiles.active' = $profile
    'cyberphone.reset-demo-enabled' = $resetDemo
    'cyberphone.bank-name' = $bankName
    'cyberphone.bank-account' = $bankAccount
    'cyberphone.bank-owner' = $bankOwner
    'cyberphone.payment-qr-url' = $paymentQrUrl
}

$managedKeys = @($properties.Keys) + @(
    'cyberphone.dev-admin-enabled',
    'cyberphone.dev-admin-email',
    'cyberphone.dev-admin-password'
)

$contents = @()

foreach ($key in $properties.Keys) {
    $contents += (
        $key + '=' + (Escape-Properties ([string]$properties[$key]))
    )
}

foreach ($line in $oldLines) {
    if ($line -match '^\s*([^#!\s:=]+)\s*[=:]') {
        if ($Matches[1] -cin $managedKeys) {
            continue
        }
    }

    $contents += $line
}

Write-Host ""
Write-Host "========== 5. XAC NHAN ==========" -ForegroundColor Cyan
Write-Host "Database URL : $dbUrl"
Write-Host "SQL Username : $login"
Write-Host "Profile      : $profile"
Write-Host "Reset Demo   : $resetDemo"
Write-Host "Config File  : $target"

$confirm = Read-Value 'Xac nhan luu cau hinh (Y/N)' 'Y'

if ($confirm.ToUpperInvariant() -ne 'Y') {
    Write-Host "Da huy. Cau hinh cu khong thay doi." -ForegroundColor Yellow
    exit 0
}

$tempFile = Join-Path $folder (
    'application-local.' + [Guid]::NewGuid().ToString('N') + '.tmp'
)

try {
    [System.IO.File]::WriteAllLines(
        $tempFile,
        [string[]]$contents,
        [System.Text.UTF8Encoding]::new($false)
    )

    if (Test-Path -LiteralPath $target) {
        $backupFile = Join-Path $folder (
            'application-local.' + [Guid]::NewGuid().ToString('N') + '.bak'
        )

        [System.IO.File]::Replace(
            $tempFile,
            $target,
            $backupFile
        )

        try {
            Remove-Item -LiteralPath $backupFile -Force -ErrorAction Stop
        } catch {
            Write-Warning "Da luu cau hinh moi, nhung chua xoa duoc file backup: $backupFile"
        }
    } else {
        [System.IO.File]::Move($tempFile, $target)
    }
} finally {
    if (Test-Path -LiteralPath $tempFile) {
        Remove-Item -LiteralPath $tempFile -Force
    }
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Green
Write-Host "CAU HINH BACKEND THANH CONG" -ForegroundColor Green
Write-Host "Saved: $target"
Write-Host "Script khong thuc hien thay doi Database."
Write-Host "KHONG commit file cau hinh nay."
Write-Host "========================================" -ForegroundColor Green
