@echo off
REM Deploy Helper Backend Startup Script for Windows

echo Starting Deploy Helper Backend Service...

REM Change to service directory
cd /d "%~dp0\deploy-service"

REM Build the project
echo Building the project...
call mvnw.cmd clean package -DskipTests

if %ERRORLEVEL% neq 0 (
    echo Build failed!
    pause
    exit /b 1
)

REM Find the JAR file
for /f "delims=" %%i in ('dir /b target\*.jar ^| findstr /v sources') do set JAR_FILE=target\%%i

if "%JAR_FILE%"=="" (
    echo No JAR file found in target directory!
    pause
    exit /b 1
)

echo Starting service with JAR: %JAR_FILE%

REM Start the service
java -jar "%JAR_FILE%" --spring.profiles.active=prod

echo Deploy Helper Backend Service stopped.
pause