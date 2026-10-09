# Собирает установщик dist\FixByteScreensaver-Setup-<версия>.exe.
# Требуется Inno Setup 6+ (iscc), например: scoop bucket add extras; scoop install inno-setup
[CmdletBinding()]
param(
    # Не пересобирать app-image, если dist\FixByteScreensaver уже собран.
    [switch]$SkipAppImage
)

$ErrorActionPreference = "Stop"

$projectRoot = Resolve-Path (Join-Path $PSScriptRoot "..")

function Find-Iscc {
    $command = Get-Command "iscc" -ErrorAction SilentlyContinue
    if ($null -ne $command) {
        return $command.Source
    }
    $candidates = @(
        (Join-Path ${env:ProgramFiles(x86)} "Inno Setup 6\ISCC.exe"),
        (Join-Path $env:ProgramFiles "Inno Setup 6\ISCC.exe"),
        (Join-Path $env:LOCALAPPDATA "Programs\Inno Setup 6\ISCC.exe")
    )
    foreach ($candidate in $candidates) {
        if (Test-Path -LiteralPath $candidate) {
            return $candidate
        }
    }
    throw "Inno Setup compiler (ISCC.exe) not found. Install it: scoop bucket add extras; scoop install inno-setup"
}

$iscc = Find-Iscc

if (-not $SkipAppImage) {
    & (Join-Path $PSScriptRoot "build-scr.ps1")
}

$jarFile = Get-ChildItem -Path (Join-Path $projectRoot "target") -Filter "*-all.jar" | Select-Object -First 1
if ($null -eq $jarFile -or $jarFile.Name -notmatch '^.+-(\d+(\.\d+){0,3})-all\.jar$') {
    throw "Cannot determine app version from target\*-all.jar."
}
$version = $Matches[1]

Write-Host "Build installer $version with Inno Setup..."
& $iscc "/Qp" "/DAppVersion=$version" (Join-Path $projectRoot "installer\FixByteScreensaver.iss")
if ($LASTEXITCODE -ne 0) {
    throw "Inno Setup compilation failed."
}

$setupPath = Join-Path $projectRoot "dist\FixByteScreensaver-Setup-$version.exe"
Write-Host "Done. Installer: $setupPath"
