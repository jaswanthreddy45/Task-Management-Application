@echo off
echo Starting Todo List Application...

:: Check if bin directory exists, if not create it and compile
if not exist bin (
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