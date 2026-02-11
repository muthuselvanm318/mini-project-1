@echo off
echo Starting College Community Platform GUI...
echo.
echo Compiling Java files...
javac *.java
if %ERRORLEVEL% NEQ 0 (
    echo Compilation failed!
    pause
    exit /b 1
)

echo Compilation successful!
echo Starting GUI application...
echo.
java CommunityAppSwingGUI
pause
