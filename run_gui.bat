@echo off
echo Compiling College Community Platform GUI...
javac CommunityAppSwingGUI.java DataManager.java CommunityApp.java

if %errorlevel% neq 0 (
    echo Compilation failed!
    pause
    exit /b 1
)

echo Compilation successful!
echo Starting College Community Platform (Swing GUI Version)...
echo.
java CommunityAppSwingGUI

pause
