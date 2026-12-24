@echo off
echo Compiling Todo List Application...

:: Create bin directory if it doesn't exist
if not exist bin mkdir bin

:: Compile all Java files
javac -d bin src/main/java/todolist/*.java

echo Compilation complete.
echo Running the application...

:: Run the application
java -cp bin todolist.TodoList

pause 