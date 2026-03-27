$ErrorActionPreference = "Stop"

$projectRoot = Resolve-Path (Join-Path $PSScriptRoot "..")
Push-Location $projectRoot

try {
    Write-Host "[1/4] Build shaded jar..."
    & mvn -q -DskipTests clean package
    if ($LASTEXITCODE -ne 0) {
        throw "Maven build failed."
    }

    $jarFile = Get-ChildItem -Path (Join-Path $projectRoot "target") -Filter "*-all.jar" | Select-Object -First 1
    if ($null -eq $jarFile) {
        throw "Shaded jar with suffix '-all.jar' was not found in target/."
    }
    $jarName = $jarFile.Name

    Write-Host "[2/4] Prepare dist directory..."
    $distDir = Join-Path $projectRoot "dist"
    if (Test-Path $distDir) {
        Remove-Item -Path $distDir -Recurse -Force
    }
    New-Item -ItemType Directory -Path $distDir | Out-Null

    Write-Host "[3/4] Build Windows launcher with jpackage..."
    $args = @(
        "--type", "app-image",
        "--name", "FixByteScreensaver",
        "--input", (Join-Path $projectRoot "target"),
        "--main-jar", $jarName,
        "--main-class", "FixByteScreensaver",
        "--dest", $distDir
    )

    $iconPath = Join-Path $projectRoot "src\main\resources\icon.ico"
    if (Test-Path $iconPath) {
        $args += @("--icon", $iconPath)
    }

    & jpackage @args
    if ($LASTEXITCODE -ne 0) {
        throw "jpackage failed. Ensure JDK 17+ with jpackage is installed."
    }

    Write-Host "[4/4] Create .scr wrapper executable..."
    $exePath = Join-Path $distDir "FixByteScreensaver\FixByteScreensaver.exe"
    if (-not (Test-Path $exePath)) {
        throw "Launcher EXE not found: $exePath"
    }

    $scrPath = Join-Path $distDir "FixByteScreensaver.scr"
    Copy-Item -Path $exePath -Destination $scrPath -Force

    Write-Host "Done. SCR generated: $scrPath"
}
finally {
    Pop-Location
}

