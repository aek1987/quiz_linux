@echo off
setlocal EnableExtensions EnableDelayedExpansion
cd /d "%~dp0"
set "APP_PORT=8080"
if not defined APP_HOST set "APP_HOST=localhost"
set "APP_URL=http://%APP_HOST%:%APP_PORT%/"

netstat -ano | findstr /R /C:":%APP_PORT% .*LISTENING" >nul
if not errorlevel 1 (
    echo Le service est deja actif sur le port %APP_PORT%.
    start "" "%APP_URL%"
    exit /b 0
)

echo Demarrage du service sur %APP_URL%...
echo (Ctrl+C pour arreter)
start "quizApp" /B java -jar quizApp-1.9.1.jar --spring.main.sources=dz.quiz.QuizApp

for /L %%i in (1,1,90) do (
    netstat -ano | findstr /R /C:":%APP_PORT% .*LISTENING" >nul
    if not errorlevel 1 (
        start "" "%APP_URL%"
        exit /b 0
    )
    timeout /t 1 /nobreak >nul
)

echo Le service n'a pas ouvert le port %APP_PORT% apres 90 secondes.
exit /b 1
