# Library of TADU v1.0

A Java console application for managing a library catalog and loans. It lets users add, list, lend, return, and remove books. Two sample books are loaded at startup. Data is held in memory and is lost when the application closes. No Maven, Gradle, or database is required.

## 1. Requirements and installation

- JDK 17 or later (JDK 21 recommended).
- Git and Visual Studio Code (recommended for the challenge).
- On Windows, install the JDK from PowerShell:

```powershell
winget install --id EclipseAdoptium.Temurin.21.JDK -e
```

Alternatively, download JDK 21 from https://adoptium.net/temurin/releases/ (choose the Windows installer that matches your computer's architecture; enable PATH and JAVA_HOME if offered). Restart the terminal or VS Code after installation.

```powershell
java -version
javac -version
```

## 2. Compile and run

Unzip the archive or clone the repository. Open the repository root in VS Code and run the following in a terminal (Windows, Linux, or macOS):

```sh
javac -encoding UTF-8 -d out src/main/java/library/Book.java src/main/java/library/Library.java src/main/java/library/CatalogExporter.java src/main/java/library/ExportFormat.java src/main/java/library/ExportPreview.java src/main/java/library/Main.java
java -cp out library.Main
```

`javac` compiles the `.java` files into `.class` bytecode in `out/`; `-encoding UTF-8` sets the character encoding and `-d out` sets the output directory. `java` runs the main class through the JVM; `-cp out` specifies where to find classes, and `library.Main` includes the package name. Recompile after changing Java source files.

## 3. Usage

| Option | Action |
|---|---|
| 1 | List books, IDs, titles, authors, and loan status. |
| 2 | Add a book with a title and author. |
| 3 | Lend an available book by ID and borrower name. |
| 4 | Return a book by ID. |
| 5 | Remove an available book by ID. |
| 6 | Export the current catalog as UTF-8 plain text or CSV. |
| 0 | Exit. |

### Export the catalog

Choose option 6 to export the current catalog. Select **Plain text** or **CSV**, then enter the output file name or path. If you leave the path empty, the default is `library-export.txt` for plain text or `library-export.csv` for CSV. Relative paths are resolved from the application's working directory. The export is written as UTF-8.

Before saving, the application previews the selected format, normalized destination, and number of books. Confirm to continue or cancel to return to the menu without changing the destination. If the destination already exists, a separate overwrite confirmation is required; declining it leaves the existing file unchanged.

Plain-text files have a header and one row per book:

```text
ID | Title | Author | Status
1 | Don Quixote | Miguel de Cervantes | Available
2 | The Metamorphosis | Franz Kafka | Lent to Alex
```

CSV uses the same information with a header row. Every field is quoted; quotes inside values are doubled:

```csv
"ID","Title","Author","Status"
"1","Don Quixote","Miguel de Cervantes","Available"
"2","The Metamorphosis","Franz Kafka","Lent to Alex"
```

CSV files have the columns `ID`, `Title`, `Author`, and `Status`; fields are quoted and embedded quotes are escaped. The export is a snapshot for sharing or saving; it is not automatically imported when the application starts and does not replace the in-memory catalog. If a format is not recognized, select Plain text or CSV. If saving fails, check that the destination folder exists and is writable, that the destination is a file rather than a folder, and that the file is not blocked by another application. Choose a different path if needed, then retry from the menu.

## 4. Project structure

- `src/main/java/library/Main.java`: console menu and input/output.
- `src/main/java/library/Book.java`: book data model.
- `src/main/java/library/Library.java`: catalog, loans, and validation.
- `src/main/java/library/CatalogExporter.java`: text/CSV serialization and guarded file writing.
- `src/main/java/library/ExportFormat.java` and `ExportPreview.java`: export choices and pre-save details.
- `docs/`: architecture and future-version documentation.
- `tests/`: starter tests and future test reports.
- `.github/`: issue, pull request, branch, commit, milestone, and release templates and guidance.
- `.gitignore`: excludes binaries, local files, and generated data.

## 5. Tests

After compiling the project, run:

```sh
javac -encoding UTF-8 -cp out -d out tests/LibraryTest.java
java -cp out LibraryTest
```

Also see [manual test cases](tests/README.md) and the [architecture overview](docs/architecture.md).

## 6. Individual challenge workflow

Each student manages their own repository and completes the three roadmap milestones and their nine issues. The group is used exclusively for the final presentation; Git tasks are not shared and the repository is not shared.

Publish the initial version on `main`, create `develop` from it, and publish both branches. Create one branch per issue. DOCS and FEATURE branches start from `develop`; TEST may start from FEATURE to test the improvement. When the three tasks for a milestone are ready, open pull requests in the order DOCS, FEATURE, and TEST, then merge them into `develop` using merge commits. Issue pull requests target `develop` (use `Refs #N`). Once all three milestone issues are integrated into `develop`, open a pull request from `develop` to `main` with `Closes #N` for each completed issue. Review your changes, merge, update branches, and create the corresponding tag/release. Do not work directly on `main` or `develop`. See [.github/CONTRIBUTING.md](.github/CONTRIBUTING.md).

The branch, commit, milestone, and release templates are used manually. Create any missing labels before opening issues. Do not commit `out/` or local data.
