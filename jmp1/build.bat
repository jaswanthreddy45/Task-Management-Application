@echo off
echo Compiling Todo List application...

:: Create directories if they don't exist
mkdir src\main\java\todolist 2>nul
mkdir bin 2>nul

:: Move source files to correct package directory if they exist in wrong location
move /Y src\todolist\*.java src\main\java\todolist\ 2>nul
move /Y src\*.java src\main\java\todolist\ 2>nul

:: Compile the source files
javac -d bin src\main\java\todolist\*.java

if errorlevel 1 (
    echo Compilation failed!
    pause
    exit /b 1
)

echo Compilation successful!
echo Running the application...

:: Run the application
java -cp bin todolist.LoginPage

pause 