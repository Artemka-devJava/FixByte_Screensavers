param(
    [string]$ScrPath = ""
)

if ([string]::IsNullOrWhiteSpace($ScrPath)) {
    $ScrPath = Join-Path $PSScriptRoot "..\dist\FixByteScreensaver.scr"
}

$projectRoot = Resolve-Path (Join-Path $PSScriptRoot "..")
$distRoot = Join-Path $projectRoot "dist"
$appImageRoot = Join-Path $distRoot "FixByteScreensaver"

$resolvedScrPath = Resolve-Path $ScrPath -ErrorAction Stop
$system32Path = Join-Path $env:WINDIR "System32"
$destinationScr = Join-Path $system32Path "FixByteScreensaver.scr"

if (-not (Test-Path $appImageRoot)) {
    throw "App image not found: $appImageRoot. Run scripts\build-scr.ps1 first."
}

# jpackage launcher reads FixByteScreensaver.cfg via %APPDIR%\app, so .scr must have app/runtime next to it.
$sourceAppDir = Join-Path $appImageRoot "app"
$sourceRuntimeDir = Join-Path $appImageRoot "runtime"
if (-not (Test-Path $sourceAppDir)) {
    throw "Missing app directory: $sourceAppDir"
}
if (-not (Test-Path $sourceRuntimeDir)) {
    throw "Missing runtime directory: $sourceRuntimeDir"
}

Copy-Item -Path $resolvedScrPath -Destination $destinationScr -Force
Copy-Item -Path $sourceAppDir -Destination (Join-Path $system32Path "app") -Recurse -Force
Copy-Item -Path $sourceRuntimeDir -Destination (Join-Path $system32Path "runtime") -Recurse -Force

Write-Host "Installed to: $destinationScr"
Write-Host "Support files installed to: $(Join-Path $system32Path 'app') and $(Join-Path $system32Path 'runtime')"
Write-Host "Open 'Screen Saver Settings' in Windows and select FixByteScreensaver."

