# Assignment

**Github fork link**: https://github.com/Khoagoodkid/sudoku-desktop-game

## 1. Getting the system running

**Environment**: Windows 11 (64-bit), Visual Studio Code, Oracle JDK 27.0.1.0.3, and Apache Maven 3.10.2.

**Steps**:

1. Clone the github repo using `git clone https://github.com/Oskarowski/sudoku-desktop-game.git` and go to directory `cd sudoku-desktop-game`
2. Build the project using `mvn install`
3. Run the application using `mvn javafx:run -pl View`

**Build errors & Diagnose**:
On step 2, after running `mvn install`, I encountered some build errors. I started to
investigate by reading the stack trace and found out that there were a lot of bugs/errors in `JdbcDao/target` folder. I followed the compiler output to `Keys.java` under `JdbcDao/target/generated-sources/jooq`, where it reported that it could not resolve ForeignKeyRule. Since `Keys.java` was generated, I inspected the jOOQ dependencies and code-generation plugin configuration in the root and `JdbcDao` POMs. I suspected that it was version mismatch between the jOOQ code generator and the jOOQ runtime library. The root `pom.xml` already specified 3.19.9, and I did not capture the generator version Maven used during the failed build. Thus, I inserted the following version to jooq-codegen-maven plugin in `JdbcDao/pom.xml`

```{java}
<version>3.19.9</version>
```

And then I clean old build and regenerate new jOOQ-regenerated files

```
mvn clean
mvn generate-sources
mvn install
```

Finally, the error had been resolved and I also successfully run the application using `mvn javafx:run -pl View`

**Reference I used**:  https://blog.jooq.org/cannot-resolve-symbol-version_3_17-in-jooq-generated-code/

### Build success

![Build success](pics/build_success.png)

### Run application success

![App launch success](pics/app_launch_success.png)

## 2. Understanding the System

The application is a Java-based desktop application designed to provide a digital environment for playing Sudoku puzzles. It solves an array of problems that traditional paper-based Sudoku have. For example, it introduces different levels of difficulty (easy, medium, hard) or provides a comfortable and interactive graphical interface. However, the most important problem it solves, in my opinon, is allowing users to save their unfinished games and continue at where they left later.

### Features

- **Difficulty levels**: allows users to pick the difficulty based on their preference. Difficulty is measured by how many numbers are given at the start of the game (i.e. easy gives more numbers initially while hard gives very few numbers)

- **Multilingual support**: introduces 2 options of languages (English and Polski)

- **Save and Load Game**: allows players to save their current game progress to a local file and restore previously saved Sudoku boards.

- **Sudoku puzzle generation**: automatically randomly generates Sudoku boards for players to solve.

- **Interactive gameplay**: allows users to enter and modify numbers through a graphical interface.

- **Board validation**: checks whether the Sudoku board satisfies the game rules.

- **Sudoku solver**: uses a backtracking algorithm to solve Sudoku puzzles automatically at the logic layer.

- **Graphical user interface**: provides a desktop interface built with JavaFX.

- **Database Integration**: supports saving and retrieving Sudoku boards using SQLite.

### User interactions

Users interact with the application through a JavaFX graphical user interface using a mouse and keyboard.

- Start a new game, select a difficulty level to generate a Sudoku puzzle.
- Exit the game by pressing `Exit Game` button
- Enter numbers by selecting editable cells on the Sudoku board and entering numbers from 1 to 9.
- Modify answers by updating or removing previously entered numbers to correct mistakes.
- Save game by hitting `Save Game` button to store the current game progress in a local file or database.
- Load game from the start menu by choosing the saved file to retrieve a previously saved Sudoku board and continue playing.
- Switch between English and Polish through the interface.

### Name in UI

My name is labeled at the bottom of the image

![Build success](pics/name_in_ui.png)

## 3. Architecture Exploration and Reflection

### Architecture

The application follows MVC where

- Model: represents Sudoku boards, cells, game rules, puzzle generation and solving algorithms.
- View: hisplays the Sudoku board, menus, buttons and input fields using JavaFX and FXML.
- Controller: handles user input, processes button clicks, communicates with the model and coordinates UI updates.

### Responsibilties accross packages/classes

There are 4 main packages, each has their own responsiblity

- Model: manages game state, Sudoku rules, board representation, puzzle generation and solving algorithms.
- View: handles GUI rendering, user input, event handling, navigation and language selection. Contains both View and Controller responsibilities.
- Dao: provides data access abstractions and file-based persistence.
- JdbcDao: handles database connections, SQL operations, and persistent storage using SQLite and jOOQ

### UI and Logic separation

The application partly separates between UI and Logic through it View and Model modules. The View (or UI) is responsible for presenting information and handling user interactions, while the Model (or logic) is responsible for Sudoku rules, board state and puzzle-solving algorithms

**Examples**:

- UI displays a 9x9 grid of input fields, Logic handles generating initial numbers and storing numbers typed in

- UI builds `Save` button, Logic handles saving the game by delegating persistence to `Dao` and `JdbcDao` modules

However, the `DifficultyEnum` class in the `view` package is responsible for removing cells from the Sudoku board based on the selected difficulty. This represents business logic implemented within the presentation module, weakening the separation of concerns.

### High coupling

`DifficultyEnum` class has tight coupling with the random number generator because it directly creates an instance of Random inside its method

```
Random random = new Random();
```

This reduces flexibility and testability since we're not be able to switch between different random generators easily

### Low Cohesion

An example of weak cohesion is the `DifficultyEnum` class in the `view` package. Besides defining difficulty levels, the class also implements logic through the `clearSudokuFieldsFromSudokuBoardBasedOnDifficulty()` method. This method generates random coordinates and directly modifies the values of Sudoku fields.

### Reflection

Overall, the modular architecture makes the application easier to maintain by separating core game logic, presentation and data persistence. However, the separation of responsibilities is not consistently enforced, as demonstrated by the placement of DifficultyEnum. Moving puzzle-generation logic into the Model module and reducing unnecessary dependencies would improve maintainability, testability and reusability.

## 4. Testing and Build State

There are tests present in the repository. They are runnable using `mvn test`.

Some of the tests live in `Model` package to test board generation, board validation, cell manipulation, and solving algorithms. Some live in `Dao` package to check that a file DAO is created and test saving and loading Sudoku boards through file serialization. Some live in `JdbcDao` to test database operations, including storing and retrieving Sudoku boards.

**Coverage**: All the tests only cover board model and saving/loading valid/unvalid games. They don't cover behaviors during the game such as users enter invalid numbers or the algorithm to recognize correctly solved board. This low code coverage implies increasing risk of undetected bugs, particularly when modifications are made to gameplay functionality. 

However, high code coverage does not imply that all possible scenarios or edge cases have been tested, since code coverage only tells us which parts of the source code are executed not whether all behaviors are correctly verified.

### Test run success

![Test run success](pics/test_run_success.png)

### One additional JUnit test

I chose to test the behavior of `clearSudokuFieldsFromSudokuBoardBasedOnDifficulty()` function in `DifficultyEnum` class to see if it properly removes the correct number of cell values when generating new board for easy mode.

My test is unit test because it only tests the behavior of a specific function with an in-memory board and solver (not behavior accross many parts of the system, not launching JavaFX or accessing storage)

There is no refactoring required to enable testability and it lives in `View/src/test/java/sudoku/view/DifficultyTest.java`


## 5. Identifying a Maintenance Opportunity

### Bug: Players can change the starting clues/numbers

I found a bug where players can change or delete the numbers given at the start of a game. In `GameController.java`, the `createTextField()` method creates an editable text field for every cell, including the starting clues. Its listener sends changes directly to `SudokuField.setValue()`.

**Changes needed**: These clues should stay fixed so players solve the puzzle using the numbers they were given.

### Affected classes and modules

I would expect a fix to affect these files:

- `View/src/main/java/sudoku/view/GameController.java`: I would make starting clues read-only while keeping answer cells editable.
- `Model/src/main/java/sudoku/model/models/SudokuField.java`: I would store whether a cell is a starting clue, since its current value alone cannot tell me this after a player enters an answer.
- `View/src/main/java/sudoku/view/DifficultyEnum.java`: I would mark the remaining numbers as starting clues after this class removes cells from the solved board.
- `Dao/src/main/java/sudoku/dao/models/FileSudokuBoardDao.java` and `JdbcDao/src/main/java/sudoku/jdbcdao/JdbcSudokuBoardDao.java`: I would check file saving and update database saving and loading to preserve which cells are starting clues. The database schema would also need to store this information.

### Architectural risk

If I lock cells too early, the solver or difficulty logic could fail to change them. If I simply lock every filled cell when loading a game, I would also lock the player's previous answers. Older persistence implementation does not store which numbers are starting clues, so I would need to decide how to handle them. I would protect this change with tests that check clues cannot be edited, answers can still be changed or cleared, and saving and loading keeps the same clue information. I would also check that puzzle generation and completion checks still work.

### Where I would introduce a seam

I would introduce a seam between the UI and the model for checking whether a cell is editable. For example, the model could provide an `isClue()` method, and `GameController` could use it when creating each text field. This gives me one clear place to decide which cells players can edit and let me test that rule separately from the screen.

## 6. Overall Maintainability Assessment

I think the system has a useful structure, but it needs some improvement to stay easy to maintain. The separate `Model`, `View`, `Dao`, and `JdbcDao` modules help me find code by its purpose. However, some responsibilities cross these boundaries, which makes changes harder to isolate.

### System maintenance

Based on the local git history, there are not any signs of recent active maintenance. The latest commit is on June 23, 2024. Earlier commits show work on the main menu, translations, icons, and documentation; this only shows past improvement.

**Note:** If you view the commits and see the commits that are created by "unknown", it was me (I forgot to git config my email and username so that's why it displayed unknown)

![Git history](pics/git_history.png)

### Technical debt

There are some technical debts in the build and code:
-  The jOOQ version mismatch described in Section 1 made the project harder to build and review
- In `DifficultyEnum.java`, there is a TODO about board size, but the method still sets `boardSize` to 9 instead of using the model's size (i.e. TODO has not been done yet)
- Some error handlers (e.g. try/catch block) only call `printStackTrace()` or write logs (e.g. in `JdbcSudokuBoardDao.java`, `GameController.java`), leaving players without a clear description of why the action is failing.

### SOLID

The Single Responsibility Principle is violated in `DifficultyEnum.java` (it defines difficulty choices and also changes the board to create a puzzle) and `MainMenuController.java` (handles navigation, language changes, loading games, and database path setup). These give the classes several reasons to change.

The Open/Closed Principle is partly supported by `SaveSudokuBoardStrategy.java`. `GameController.saveSudokuGame()` accepts this abstraction, while file and database saving have separate implementations.

The Dependency Inversion Principle is also partly supported because `SudokuBoard` accepts a `SudokuSolver` in its constructor. However, `MainMenuController` and `SaveSudokuBoardToDatabaseStrategy` check whether a DAO is specifically a `JdbcSudokuBoardDao`, even though they hold it through `Dao<SudokuBoard>`. This makes them to become a concrete class and makes replacing storage with a test double harder.

For Interface Segregation, `Dao.java` provides a small interface for reading, writing, listing, and closing storage. In my opinion, no needed to split it for the current system.

Liskov Substitution is also violated. The two `Dao<SudokuBoard>` have different implementations of handling missing saves: `JdbcSudokuBoardDao.read()` returns null when a name is missing, while `FileSudokuBoardDao.read()` throws an exception for a missing file.

### Extending the system

I think small extensions (e.g. another language or saving option) would be more plausible and manageable because resource bundles and saving strategies already provide useful extension points. However, larger changes would be much harder. For example:

- Supporting different board sizes will affect `SudokuBoard` constants, the controller's default size, difficulty logic, and database loops that assume nine rows and columns.
- The bug identifed in Section 5 also shows that one gameplay change can reach the UI, model, and saved data. 

This represents really tight coupling. Changing a feature is now becoming more expensive and difficult to manage when several modules must change at the same time.

### Improvement recommendation

I would suggest doing incremental improvements using Strangler Fig. In other words, replace one piece at a time, slowly transfer the calls to the new code, and finally remove the old code. Given that there are already certain modules and interfaces that can be used, I do not think that it is necessary to start a total rewrite of the code.

For instance, I would introduce an interface for storing between the controllers and the code of the DAO and also implement the adapter initially for the old behavior. Then, I would make sure that loading from the database is implemented in the new way, whereas the file loading remains the same. Finally, after that, I would get rid of the old paths after testing saving, loading, and old saves.

