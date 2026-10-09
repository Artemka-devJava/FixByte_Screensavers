param(
    [string]$Mode = "/s",
    [string]$PreviewHandle = ""
)

$jarFile = Get-ChildItem -Path (Join-Path $PSScriptRoot "..\target") -Filter "*-all.jar" -ErrorAction SilentlyContinue |
        Select-Object -First 1
if ($null -eq $jarFile) {
    throw "Shaded jar (*-all.jar) not found in target/. Run 'mvn clean package' first."
}

$javaArgs = @("-jar", "`"$($jarFile.FullName)`"", $Mode)
if ($Mode -eq "/p" -and -not [string]::IsNullOrWhiteSpace($PreviewHandle)) {
    $javaArgs += $PreviewHandle
}
Start-Process -FilePath "javaw" -ArgumentList $javaArgs
