@echo off
setlocal

set "MODE=%~1"
if "%MODE%"=="" set "MODE=/s"
set "EXTRA=%~2"

set "JAR="
for %%F in ("%~dp0..\target\*-all.jar") do set "JAR=%%~fF"
if not defined JAR (
    echo Shaded jar ^(*-all.jar^) not found in "%~dp0..\target"
    echo Build first: mvn clean package
    exit /b 1
)

if "%MODE%"=="/p" (
    start "" javaw -jar "%JAR%" /p %EXTRA%
) else (
    start "" javaw -jar "%JAR%" "%MODE%"
)

endlocal
