@echo off
setlocal enabledelayedexpansion

echo Todo List Application Setup
echo =========================
echo.

:choose_location
echo Where would you like to install the Todo List application?
echo 1. Desktop
echo 2. Documents
echo 3. Custom location
echo.
set /p choice="Enter your choice (1-3): "

if "%choice%"=="1" (
    set "INSTALL_DIR=%USERPROFILE%\Desktop\TodoListApp"
) else if "%choice%"=="2" (
    set "INSTALL_DIR=%USERPROFILE%\Documents\TodoListApp"
) else if "%choice%"=="3" (
    echo.
    echo Please enter the full path where you want to install the application
    echo Example: C:\MyApps\TodoList
    echo.
    set /p INSTALL_DIR="Installation path: "
) else (
    echo Invalid choice. Please try again.
    echo.
    goto choose_location
)

echo.
echo Installing to: %INSTALL_DIR%
echo.

:: Create installation directory
if not exist "%INSTALL_DIR%" (
    mkdir "%INSTALL_DIR%"
) else (
    echo Warning: Directory already exists. Files may be overwritten.
    set /p confirm="Continue? (Y/N): "
    if /i not "!confirm!"=="Y" goto :eof
)

:: Create directory structure
mkdir "%INSTALL_DIR%\src\main\java\todolist" 2>nul

:: Copy source files
echo Copying files...
xcopy /Y /Q "src\main\java\todolist\*.java" "%INSTALL_DIR%\src\main\java\todolist\"

:: Copy run.bat
copy /Y "run.bat" "%INSTALL_DIR%" >nul

:: Copy tasks.dat if it exists
if exist "tasks.dat" (
    copy /Y "tasks.dat" "%INSTALL_DIR%" >nul
)

:: Create desktop shortcut
echo.
set /p create_shortcut="Would you like to create a desktop shortcut? (Y/N): "
if /i "%create_shortcut%"=="Y" (
    echo Creating shortcut...
    powershell "$WS = New-Object -ComObject WScript.Shell; $SC = $WS.CreateShortcut('%USERPROFILE%\Desktop\Todo List.lnk'); $SC.TargetPath = '%INSTALL_DIR%\run.bat'; $SC.WorkingDirectory = '%INSTALL_DIR%'; $SC.Save()"
)

echo.
echo Installation complete!
echo.
echo You can now:
echo 1. Go to %INSTALL_DIR%
echo 2. Double-click run.bat to start the application
if /i "%create_shortcut%"=="Y" echo 3. Use the shortcut on your desktop
echo.
echo Note: The application requires Java (JDK 8 or higher) to be installed.
echo.

:: Offer to run the application
set /p run_now="Would you like to run the application now? (Y/N): "
if /i "%run_now%"=="Y" (
    cd /d "%INSTALL_DIR%"
    call run.bat
)

pause 