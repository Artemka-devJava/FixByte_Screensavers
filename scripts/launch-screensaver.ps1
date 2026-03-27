param(
    [string]$Mode = "/s",
    [string]$PreviewHandle = ""
)

$jarPath = Join-Path $PSScriptRoot "..\target\Screensaver-1.0-SNAPSHOT-all.jar"
if (-not (Test-Path $jarPath)) {
    throw "Jar not found: $jarPath. Run 'mvn clean package' first."
}

if ($Mode -eq "/p") {
    Start-Process -FilePath "javaw" -ArgumentList @("-jar", $jarPath, "/p", $PreviewHandle)
} else {
    Start-Process -FilePath "javaw" -ArgumentList @("-jar", $jarPath, $Mode)
}

