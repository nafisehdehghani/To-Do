

# To-Do List Application

A Java-based command-line To-Do List application developed to implement User Stories 1–12.

The project uses object-oriented design principles, in-memory repositories, and a layered structure to separate domain logic, data access, application services, and user interaction.

## Technologies

- Java 17 or higher
- Object-Oriented Programming
- In-Memory Storage
- Git and GitHub

## Features

- User registration and login
- User session management
- To-Do list management
- Task management
- Task priorities and due dates
- Password hashing using PBKDF2

## Running the Application

### Linux / macOS

Compile the source files:

```bash
mkdir -p out
javac -encoding UTF-8 -d out $(find src -name "*.java")
```

Run the application:

```bash
java -cp out todo.Main
```

### Windows PowerShell

Set the console encoding to UTF-8:

```powershell
chcp 65001
```

Compile the source files:

```powershell
New-Item -ItemType Directory -Force out | Out-Null
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
```

Run the application:

```powershell
java -cp out todo.Main
```

**Note:** The application uses in-memory storage. All data is lost when the application is closed.

The Windows console may not display or read Persian text correctly. The built-in IntelliJ terminal is an alternative.

## Running Tests

### Linux / macOS

```bash
mkdir -p out
javac -encoding UTF-8 -d out $(find src test -name "*.java")
java -cp out todo.StoryTests
```

### Windows PowerShell

```powershell
New-Item -ItemType Directory -Force out | Out-Null
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse src,test -Filter *.java).FullName
java -cp out todo.StoryTests
```

## Project Structure

| Package | Responsibility |
|---|---|
| `todo.model` | Entities, value objects, and domain rules |
| `todo.repository` | Repository interfaces and in-memory implementations |
| `todo.service` | Application logic, user sessions, and password hashing |
| `todo.cli` | Command-line menus, input, and output |
| `todo.Main` | Application startup and dependency wiring |

## Design Decisions

- Usernames and list names are case-sensitive (`Ali` and `ali` are treated as different values).
- Passwords are hashed using PBKDF2 with a salt.
- Password characters are visible while typing.
- Due dates must be entered in the Gregorian `YYYY-MM-DD` format.
- The current date is obtained from the system clock.
- When editing a task, an existing past due date can remain unchanged. Only a newly entered due date is validated.

## Diagrams

The project includes UML and user-story diagrams:

- [Domain Stories](docs/diagrams/domain-stories/)
- [Domain Model](docs/diagrams/domain-model/)
- [UML Diagrams](docs/diagrams/UML/)

## Limitations

- Data is stored in memory and is not persistent.
- The application currently provides a command-line interface.
- Password characters are visible during input.

