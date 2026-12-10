param(
  [ValidateSet('Build','Preflight','Start')][string]$Mode = 'Build'
)
$ErrorActionPreference = 'Stop'
$Backend = Split-Path $PSScriptRoot -Parent
$Main = Join-Path $Backend 'src/main/java/cyberphone/com'
$TempClasses = Join-Path $env:TEMP ('cyberphone-datn-preflight-' + [guid]::NewGuid().ToString('N'))
function Use-Java21 {
  $candidates = @()
  if (-not [string]::IsNullOrWhiteSpace($env:JAVA_HOME)) { $candidates += $env:JAVA_HOME }
  if (-not [string]::IsNullOrWhiteSpace($env:ProgramFiles)) {
    foreach ($vendor in @('Java', 'Eclipse Adoptium', 'Zulu')) {
      $vendorPath = Join-Path $env:ProgramFiles $vendor
      if (Test-Path -LiteralPath $vendorPath -PathType Container) {
        $candidates += Get-ChildItem -LiteralPath $vendorPath -Directory | ForEach-Object { $_.FullName }
      }
    }
  }
  foreach ($candidate in ($candidates | Select-Object -Unique)) {
    $javac = Join-Path $candidate 'bin\javac.exe'
    if (-not (Test-Path -LiteralPath $javac -PathType Leaf)) { continue }
    $version = (& $javac -version 2>&1 | Out-String).Trim()
    if ($version -match '^javac\s+21(?:\.|\s|$)') {
      $env:JAVA_HOME = (Resolve-Path -LiteralPath $candidate).Path
      $env:PATH = (Join-Path $env:JAVA_HOME 'bin') + ';' + $env:PATH
      return
    }
  }
  throw 'JDK 21 is required. Install JDK 21 or set JAVA_HOME to its installation directory.'
}
function Run-Step {
  param(
    [Parameter(Mandatory=$true)][string]$Executable,
    [Parameter(Mandatory=$true)][string[]]$CommandArguments
  )
  & $Executable @CommandArguments
  if ($LASTEXITCODE -ne 0) { throw "Command failed with exit code $LASTEXITCODE" }
}
try {
  Use-Java21
  if ($Mode -eq 'Preflight' -or $Mode -eq 'Start') {
    $Javac = Join-Path $env:JAVA_HOME 'bin\javac.exe'
    $Java = Join-Path $env:JAVA_HOME 'bin\java.exe'
    New-Item -ItemType Directory -Path $TempClasses -Force | Out-Null
    $Loader = Join-Path $Main 'config/TrustedRsaPemLoader.java'
    $Preflight = Join-Path $Main 'ops/BackendEnvironmentPreflight.java'
    Run-Step -Executable $Javac -CommandArguments @('-encoding','UTF-8','-d',$TempClasses,$Loader,$Preflight)
    Run-Step -Executable $Java -CommandArguments @('-cp',$TempClasses,'cyberphone.com.ops.BackendEnvironmentPreflight')
  }
  if ($Mode -eq 'Build' -or $Mode -eq 'Start') {
    $Maven = (Get-Command 'mvn.cmd' -ErrorAction Stop).Source
    Push-Location $Backend
    try {
      if ($Mode -eq 'Build') { Run-Step -Executable $Maven -CommandArguments @('-B','-ntp','clean','verify') }
      else { Run-Step -Executable $Maven -CommandArguments @('-B','-ntp','spring-boot:run') }
    } finally { Pop-Location }
  }
} finally {
  if (Test-Path $TempClasses) { Remove-Item $TempClasses -Recurse -Force }
}
