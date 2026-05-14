@echo off
echo Starting Campus Server...

REM Change to the script's directory
cd /d "%~dp0"

REM Check if the directory exists
if not exist "campus-info-platform\campus-server" (
    echo Error: Directory 'campus-info-platform\campus-server' not found.
    pause
    exit /b 1
)

cd campus-info-platform\campus-server

echo Running Maven...
call mvn spring-boot:run

if errorlevel 1 (
    echo.
    echo Error: Failed to start the server. Please check the Maven output above.
    pause
    exit /b 1
)

pause
