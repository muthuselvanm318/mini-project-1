@echo off
echo Compiling College Community Platform...
javac CommunityApp.java DataManager.java

if %errorlevel% neq 0 (
    echo Compilation failed!
    pause
    exit /b 1
)

echo Compilation successful!
echo Starting College Community Platform (Console Version)...
echo.
java CommunityApp

pause
