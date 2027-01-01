# To-Do List — User Stories 1–12

Implemented in Java (17 or higher), with a command-line interface and in-memory storage. All data is lost when the application is closed.

## Running the Application (Linux / macOS)

```bash
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out todo.Main
```

## Running the Application (Windows PowerShell)

```powershell
chcp 65001
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp out todo.Main
```

The Windows console may not display or read Persian text correctly. The built-in IntelliJ terminal is an alternative.

## Running Tests

```bash
javac -encoding UTF-8 -d out $(find src test -name "*.java")
java -cp out todo.StoryTests
```

## Project Structure

| Package | Responsibility |
|---|---|
| `todo.model` | Entities, value objects, and domain rules |
| `todo.repository` | Repository interfaces and in-memory implementations |
| `todo.service` | User story logic, user sessions, and password hashing |
| `todo.cli` | Menus, input, and output |
| `todo.Main` | Application startup and dependency wiring |

## Design Decisions

- Usernames and list names are case-sensitive (`Ali` and `ali` are treated as different values).
- Passwords are hashed using PBKDF2 with a salt. Password characters are visible while typing.
- Due dates must be entered in the Gregorian `YYYY-MM-DD` format. The current date is obtained from the system clock.
- When editing a task, an existing past due date can remain unchanged. Only a newly entered due date is validated.

## Diagrams

- `docs/diagrams/domain-stories/`: One main-flow image and one alternative-flow image for each user story.
- `docs/diagrams/domain-model/`: Domain model diagrams.
