# To Do List Application

A desktop task manager built with Java Swing.

## Quick Start

1. Install a Java Development Kit (JDK 8 or newer).
2. Open this folder in VS Code or Windows Explorer.
3. Double-click `run.bat`, or run:

```bat
run.bat
```

For a manual build:

```bat
compile.bat
java -cp bin todolist.frontend.LoginPage
```

## Login

- Default username: `admin`
- Default password: `admin`
- Additional accounts can be created from the sign-up screen.

## Project Files

- `src/main/java/todolist/frontend/` - Swing screens and user interface
- `src/main/java/todolist/backend/` - Task model and application data helpers
- `bin/` - Compiled Java classes
- `tasks.dat` - Saved tasks
- `users.properties` - User credentials
- `run.bat` - Compile when needed and launch the application
- `compile.bat` - Compile the Java source code

## Features

- Add, edit, complete, and delete tasks
- Priority and category organization
- Due dates and progress tracking
- Task statistics and progress charts
- Local task and user data storage
