@echo off
setlocal
cd /d "%~dp0"

where mvn >nul 2>nul
if errorlevel 1 (
    echo [ERROR] Maven 3.8+ is required and must be available on PATH.
    exit /b 1
)

where java >nul 2>nul
if errorlevel 1 (
    echo [ERROR] Java 17+ is required and must be available on PATH.
    exit /b 1
)

echo [1/2] Building and testing Agent Arena...
call mvn --batch-mode --no-transfer-progress clean verify
if errorlevel 1 exit /b 1

echo [2/2] Launching Agent Arena...
java -jar "target\agent-arena.jar"
exit /b %errorlevel%
