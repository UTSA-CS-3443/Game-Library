# GameZ

GameZ is a desktop game library and launcher built with JavaFX. Users can browse their library and add, update, delete and launch games.

**Team:** Nazarii Tsubera (lead, infrastructure), Jaxon Constanzo (repositories), Luke Arredondo (services), Zander Hartman (console UI)

**Design prototype:** [Figma (Simplified Design 2)](https://www.figma.com/design/gCiade6dsAYQaJixSaqB8J/Application-Project?node-id=60-30&t=ea5ZrB8rkPhgBOAH-1)

---

## Features

- **Library view.** Browse every game in your collection.
- **Add game.** Register a new game with its title, description, author, install location and cover image.
- **Update game.** Edit a game's details.
- **Delete game.** Remove a game from the library.
- **Launch game.** Start a game from its install location.

The Figma prototype shows the navigation between these screens, using "Game 2" as the selected game.

---

## Design notes

We first tried an AI-generated prototype, but it was too complex to implement, so we moved to a simpler layout that is easy to understand at a glance. We kept the color scheme from the AI prototype because it suited the app better than our original palette. The final prototype is the result of several rounds of design trial and error, aiming for a clean, minimal look.

---

## Getting started

### Requirements

- JDK 21. Gradle itself must also run on it, because Gradle 8.13 fails on newer JDKs such as 26. If you have several JDKs installed, set `JAVA_HOME` first, for example `export JAVA_HOME=$(/usr/libexec/java_home -v 21)` on macOS.
- No separate database server. SQLite is embedded.

### Run the app

```bash
# 1. Create/migrate the database (data/gamez.db)
./gradlew consoleApplication

# 2. Launch the JavaFX GUI
./gradlew run
```

On Windows, use `gradlew.bat` instead of `./gradlew`.

> Run both commands from the project root. The database path `data/gamez.db` is relative to the working directory.

### Other Gradle tasks

| Task | Description |
|---|---|
| `./gradlew run` | Launch the JavaFX GUI (`Entrypoints/GUIApplication`) |
| `./gradlew consoleApplication` | Run the console entry point, which applies database migrations (`Entrypoints/ConsoleApplication`) |
| `./gradlew test` | Run the JUnit 5 tests |
| `./gradlew jlink` | Build a self-contained runtime image under `build/` |

---

## Database

- **Engine:** SQLite, via `org.xerial:sqlite-jdbc`
- **File:** `data/gamez.db`
- **Connection:** `Infrastructure/Database.getConnection()` returns a shared connection.
- **Migrations:** `Database.migrate()` runs automatically when you start the console app. Migrations use `CREATE TABLE IF NOT EXISTS`, so running them more than once is safe.

To reset the database, delete `data/gamez.db` and run `./gradlew consoleApplication` again.

---

## Architecture

All source code lives in `src/main/java/org/example/gamez`. The project follows a clean architecture: each package has a single responsibility, and dependencies point inward toward the models.

```
Entrypoints  ──►  Controllers  ──►  Services  ──►  Repositories  ──►  Infrastructure (Database)
                                        │               │
                                        └──── Models ◄──┘
```

| Package | Responsibility | Rules |
|---|---|---|
| `Entrypoints/` | Application entry points (JavaFX GUI, console). | Wire things up and start the app. No business logic. |
| `Controllers/` | JavaFX (or console) controllers. Turn user input into service calls and update the view. | Talk to **Services** only, never to repositories or SQL. |
| `Services/` | Business logic layer. **One service per model** (e.g. `GameService`). | Validation, rules and orchestration live here. |
| `Repositories/` | Persistence layer. **One repository per model** (e.g. `GameRepository`). Maps Models ↔ SQL. | **All database access goes here.** |
| `Models/` | Domain models (e.g. `Game`). | Plain data only, with no business logic and no SQL. |
| `Infrastructure/` | Technical components that don't belong to a business domain (e.g. `Database`). | No domain knowledge. |

FXML views live in `src/main/resources/org/example/gamez/views/`.

### Adding a new domain entity

1. Create the data class in `Models/`.
2. Add its table to `Database.migrate()`.
3. Create `<Model>Repository` in `Repositories/` for its SQL.
4. Create `<Model>Service` in `Services/` for its business logic.
5. Create a controller in `Controllers/` (and an FXML view in `resources/.../views/`) to expose it in the UI.
6. If a package is accessed reflectively by JavaFX, export or open it in `src/main/java/module-info.java`.

---

## Project structure

```text
Game-Library/
├── data/
│   ├── games/                     # Game executables
│   ├── images/                    # Game cover images
│   └── gamez.db                   # SQLite database
├── gradle/                        # Gradle wrapper files
├── src/
│   └── main/
│       ├── java/
│       │   ├── org/example/gamez/
│       │   │   ├── Controllers/
│       │   │   │   ├── EditController.java
│       │   │   │   ├── GameController.java
│       │   │   │   └── HomeController.java
│       │   │   ├── Entrypoints/
│       │   │   │   ├── ConsoleApplication.java
│       │   │   │   └── GUIApplication.java
│       │   │   ├── Infrastructure/
│       │   │   │   └── Database.java
│       │   │   ├── Models/
│       │   │   │   └── Game.java
│       │   │   ├── Repositories/
│       │   │   │   └── GameRepository.java
│       │   │   └── Services/
│       │   │       └── GameService.java
│       │   └── module-info.java
│       └── resources/
│           └── org/example/gamez/views/  # FXML views
└── build.gradle.kts
```

## Known issues

- The included game executables are designed for Windows and may not run natively on macOS or Linux.
- Windows Smart App Control or other security software may prevent unsigned game executables from launching.
- Windows ARM64 systems may encounter compatibility issues with JavaFX dependencies.
- Games whose executable files have been moved or deleted cannot be launched until their file locations are updated in the library.

---

## Tech stack

- Java 21 and JavaFX 21
- Gradle (Kotlin DSL) with the Java module system
- SQLite (`sqlite-jdbc`)
- JUnit 5
