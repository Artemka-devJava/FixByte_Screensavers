@echo off
setlocal

set "MODE=%~1"
if "%MODE%"=="" set "MODE=/s"
set "EXTRA=%~2"

set "JAR=%~dp0..\target\Screensaver-1.0-SNAPSHOT-all.jar"
if not exist "%JAR%" (
    echo Jar not found: "%JAR%"
    echo Build first: mvn clean package
    exit /b 1
)

if "%MODE%"=="/p" (
    start "" javaw -jar "%JAR%" /p "%EXTRA%"
) else (
    start "" javaw -jar "%JAR%" "%MODE%"
)

endlocal

