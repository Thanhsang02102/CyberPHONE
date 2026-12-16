
$ErrorActionPreference = 'Stop'

Push-Location $PSScriptRoot

try {
    $configFile = Join-Path $PSScriptRoot 'config\application-local.properties'

    if (-not (Test-Path -LiteralPath $configFile -PathType Leaf)) {
        Write-Host 'Chua co file cau hinh Backend.' -ForegroundColor Yellow
        Write-Host 'Hay chay .\setup-local.ps1 -Reconfigure'
        exit 1
    }

    if (-not (Test-Path -LiteralPath 'pom.xml')) {
        Write-Host 'Khong tim thay pom.xml.' -ForegroundColor Red
        exit 1
    }

    if (Test-Path -LiteralPath '.\mvnw.cmd') {
        $maven = '.\mvnw.cmd'
    } elseif (Get-Command mvn -ErrorAction SilentlyContinue) {
        $maven = 'mvn'
    } else {
        Write-Host 'Khong tim thay Maven.' -ForegroundColor Red
        exit 1
    }

    Write-Host '========================================' -ForegroundColor Cyan
    Write-Host 'CYBERPHONE BACKEND V15'
    Write-Host "Config: $configFile"
    Write-Host 'Dang khoi dong Backend...'
    Write-Host '========================================' -ForegroundColor Cyan

    & $maven spring-boot:run

    exit $LASTEXITCODE
} finally {
    Pop-Location
}
