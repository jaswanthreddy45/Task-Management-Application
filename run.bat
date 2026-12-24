@echo off
echo Starting Todo List Application...

setlocal
cd /d "%~dp0"

:: Always compile first so source changes are included.
echo Compiling application...
if not exist bin mkdir bin
javac -encoding UTF-8 -d bin src\main\java\todolist\backend\*.java src\main\java\todolist\frontend\*.java
if errorlevel 1 (
    echo Compilation failed.
    pause
    exit /b 1
)

java -cp bin todolist.frontend.LoginPage
if errorlevel 1 pause
    echo First time setup - compiling application...
    mkdir bin
    javac -d bin src/main/java/todolist/*.java
)

:: Check if any source file is newer than its class file
for %%f in (src/main/java/todolist/*.java) do (
    if not exist bin/todolist/%%~nf.class (
        echo Recompiling due to changes...
        javac -d bin src/main/java/todolist/*.java
        goto :run
    )
)

:run
:: Run the application from the correct directory
cd bin
java todolist.LoginPage
cd ..

:: Don't close immediately if there's an error
if errorlevel 1 pause 