@echo off
echo Compiling Todo List Application...

setlocal
cd /d "%~dp0"

if not exist bin mkdir bin

javac -encoding UTF-8 -d bin src\main\java\todolist\backend\*.java src\main\java\todolist\frontend\*.java
if errorlevel 1 (
    echo Compilation failed.
    pause
    exit /b 1
)

echo Compilation complete.