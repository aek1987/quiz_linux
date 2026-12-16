@echo off
REM Kill any process using port 8080
REM Run this before starting the application if you get port conflicts

echo ============================================================
echo Checking for processes on port 8080...
echo ============================================================

FOR /F "tokens=5" %%P IN ('netstat -ano ^| findstr :8080 ^| findstr LISTENING') DO (
    echo Found process using port 8080: PID %%P
    echo Killing process %%P...
    taskkill /F /PID %%P
    if errorlevel 1 (
        echo Failed to kill process %%P
        echo You may need to run this script as Administrator
    ) else (
        echo Successfully killed process %%P
    )
)

echo.
echo Port 8080 should now be available
echo ============================================================
pause
