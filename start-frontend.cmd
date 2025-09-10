@echo off
REM Deploy Helper Frontend Startup Script for Windows

echo Starting Deploy Helper Frontend...

REM Change to UI directory
cd /d "%~dp0\deploy-ui"

REM Check if node_modules exists
if not exist "node_modules" (
    echo Installing dependencies...
    call npm install
)

REM Build the frontend for production
echo Building frontend for production...
call npm run build

if %ERRORLEVEL% neq 0 (
    echo Frontend build failed!
    pause
    exit /b 1
)

echo Frontend built successfully!
echo Build files are available in: %cd%\dist
echo.
echo To serve the frontend, you can:
echo 1. Use a web server to serve the 'dist' directory
echo 2. Or run 'npm run preview' for a local preview server
echo.

REM Optionally start preview server
set /p answer=Do you want to start the preview server? (y/n): 
if /i "%answer%"=="y" (
    echo Starting preview server...
    call npm run preview
)

pause