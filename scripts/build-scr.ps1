$ErrorActionPreference = "Stop"

$projectRoot = Resolve-Path (Join-Path $PSScriptRoot "..")
Push-Location $projectRoot

try {
    Write-Host "[1/4] Build shaded jar..."
    & mvn -q -DskipTests clean package
    if ($LASTEXITCODE -ne 0) {
        throw "Maven build failed."
    }

    $targetDir = Join-Path $projectRoot "target"
    $jarFile = Get-ChildItem -Path $targetDir -Filter "*-all.jar" | Select-Object -First 1
    if ($null -eq $jarFile) {
        throw "Shaded jar with suffix '-all.jar' was not found in target/."
    }

    # jpackage копирует в app-image всё содержимое --input, поэтому даём ему только итоговый jar.
    $inputDir = Join-Path $targetDir "jpackage-input"
    New-Item -ItemType Directory -Path $inputDir -Force | Out-Null
    Copy-Item -LiteralPath $jarFile.FullName -Destination $inputDir -Force

    Write-Host "[2/4] Prepare dist directory..."
    $distDir = Join-Path $projectRoot "dist"
    if (Test-Path $distDir) {
        Remove-Item -Path $distDir -Recurse -Force
    }
    New-Item -ItemType Directory -Path $distDir | Out-Null

    Write-Host "[3/4] Build Windows launcher with jpackage..."
    $jpackageArgs = @(
        "--type", "app-image",
        "--name", "FixByteScreensaver",
        "--vendor", "FixByte",
        "--input", $inputDir,
        "--main-jar", $jarFile.Name,
        "--main-class", "com.fixbyte.screensaver.FixByteScreensaver",
        "--dest", $distDir,
        # Урезанный runtime: Swing/AWT, Preferences и java.logging (нужен JNA) вместо всего JDK.
        "--add-modules", "java.desktop,java.prefs,java.logging",
        "--jlink-options", "--strip-debug --no-man-pages --no-header-files --strip-native-commands"
    )

    # JDK 22+ предупреждает о System.load из JNA и в будущем начнёт его блокировать.
    # В JDK 17-21 флага нет, и JVM с ним не стартует, поэтому добавляем его по версии jpackage.
    $jpackageMajor = [int](((& jpackage --version) -split '\.')[0])
    if ($jpackageMajor -ge 22) {
        $jpackageArgs += @("--java-options", "--enable-native-access=ALL-UNNAMED")
    }

    if ($jarFile.Name -match '^.+-(\d+(\.\d+){0,2})-all\.jar$') {
        $jpackageArgs += @("--app-version", $Matches[1])
    }

    $iconPath = Join-Path $projectRoot "src\main\resources\icon.ico"
    if (Test-Path $iconPath) {
        $jpackageArgs += @("--icon", $iconPath)
    }

    & jpackage @jpackageArgs
    if ($LASTEXITCODE -ne 0) {
        throw "jpackage failed. Ensure JDK 17+ with jpackage is installed."
    }

    $exePath = Join-Path $distDir "FixByteScreensaver\FixByteScreensaver.exe"
    if (-not (Test-Path $exePath)) {
        throw "Launcher EXE not found: $exePath"
    }

    Write-Host "[4/4] Build System32 .scr stub (MinGW)..."
    # Переходник в System32 нужен, чтобы заставка появилась в списке «Параметры заставки».
    $gcc = Get-Command "gcc" -ErrorAction SilentlyContinue
    if ($null -eq $gcc) {
        throw "gcc (MinGW-w64) not found. Install it, e.g.: scoop install mingw"
    }
    $windres = Join-Path (Split-Path -Parent $gcc.Source) "windres.exe"
    if (-not (Test-Path -LiteralPath $windres)) {
        throw "windres.exe not found next to gcc: $windres"
    }

    $stubSource = Join-Path $projectRoot "native\scr-stub"
    $stubBuild = Join-Path $targetDir "scr-stub"
    New-Item -ItemType Directory -Path $stubBuild -Force | Out-Null

    $versionParts = @(0, 0, 0, 0)
    $versionString = "0.0"
    if ($jarFile.Name -match '^.+-(\d+(\.\d+){0,3})-all\.jar$') {
        $versionString = $Matches[1]
        $parsed = $versionString.Split('.')
        for ($i = 0; $i -lt $parsed.Length; $i++) {
            $versionParts[$i] = [int]$parsed[$i]
        }
    }
    Set-Content -Path (Join-Path $stubBuild "version.h") -Encoding ascii -Value @(
        "#define APP_VERSION_NUM $($versionParts -join ',')",
        "#define APP_VERSION_STR `"$versionString`""
    )

    $resObject = Join-Path $stubBuild "stub-res.o"
    Push-Location $stubSource
    try {
        & $windres "-I$stubBuild" "stub.rc" "-O" "coff" "-o" $resObject
        if ($LASTEXITCODE -ne 0) {
            throw "windres failed."
        }
    }
    finally {
        Pop-Location
    }

    $scrPath = Join-Path $distDir "FixByteScreensaver.scr"
    & $gcc.Source "-O2" "-s" "-municode" "-mwindows" "-static" "-o" $scrPath `
        (Join-Path $stubSource "stub.c") $resObject
    if ($LASTEXITCODE -ne 0) {
        throw "gcc failed to build the .scr stub."
    }

    Write-Host "Done. App image: $(Split-Path -Parent $exePath)"
    Write-Host "      SCR stub:  $scrPath"
}
finally {
    Pop-Location
}
