# Assignment Tracker Design Doc

## Project overview

I will build a Java command line assignment tracker for college students who have deadlines across several classes. Users will manually enter assignments, view incomplete assignments in deadline order, and mark finished work as completed. Assignments will remain available after the program closes.

## 2.1: MVP and feature priorities

The MVP includes adding assignments with a title, class, and due date; listing incomplete assignments with the earliest deadline first; marking assignments as completed; and saving/loading assignments from a local file.

The completed [Eisenhower Matrix](eisenhower-matrix.md) explains which features belong in the MVP, which are planned for later versions, which supporting tasks will use libraries, and which features are cut.

## 2.2: Tech Stack

### Language

I will write the application in **Java**, using **JDK 17 or newer**. Java supports the command line interface, date handling, sorting, and file storage needed for this project.

### Libraries, packages, and commands

The MVP will use the Java standard library. No external Java libraries are required.

| Tool or package | Purpose |
| --- | --- |
| `java.util.Scanner` | Read menu choices and assignment information from the terminal. |
| `java.time.LocalDate` and `java.time.format.DateTimeFormatter` | Parse and validate due dates entered as `YYYY-MM-DD`. The MVP tracks calendar dates without times or time zones. |
| `java.util.ArrayList` and `java.util.Comparator` | Keep assignments in memory and sort upcoming assignments by due date. |
| `java.util.Properties` | Serialize assignment fields to a plain text file and read them back without building a custom escaping format. |
| `java.nio.file.Files` and `java.nio.file.Path` | Create the data directory and open the local save file for reading and writing. |
| `javac` and `java` | Compile and run the application from the terminal. These commands come with the JDK. |
| Git and GitHub | Track changes and store the source code and project documentation. |

A terminal and a text editor or Java IDE are enough for development. The MVP does not require Maven or Gradle because it has no external dependencies. The repository's existing Python PDF exporter is a documentation utility, separate from the Java application; it requires ReportLab only when regenerating the matrix PDF.

### Data storage

I will store assignments in **`data/assignments.properties`**, a local plain text file managed by Java's `Properties` class. This avoids the need for a database or an external JSON/CSV library.

Each assignment will have a unique numeric ID, title, class name, due date, and completion status. Property keys will group the fields by ID, for example:

```properties
assignment.1.title=Essay draft
assignment.1.class=English 101
assignment.1.dueDate=2026-11-10
assignment.1.completed=false
```

The application will load the file at startup and save after an assignment is added or marked as completed. Completed assignments will stay in the file, but the upcoming list will show only incomplete assignments. New IDs will be greater than the highest saved ID.

If the file does not exist yet, the application will start with an empty list. Invalid input will produce a message and let the user try again. If an existing save file cannot be read or contains invalid assignment records, the application will report the problem and stop before overwriting it. A failed save will be reported to the user.

The `data/` directory is already excluded from Git so personal assignment information stays local.

### Data sources and external access

The MVP will use **manual user input only**. Students will read deadlines from their course pages or syllabi and enter them into the terminal. The application will access its local save file to restore previously entered assignments.

There are no external APIs, course-platform connections, web scraping, accounts, or API keys in version 1.0. Importing deadlines from a course platform or calendar is a future improvement listed in the Eisenhower Matrix.

### Basic application structure

- `Assignment`: holds an assignment's ID, title, class, due date, and completion status.
- `AssignmentTracker`: adds assignments, selects incomplete work, sorts by deadline, and marks work as completed.
- `AssignmentStorage`: loads and saves assignment records using `Properties` and file utilities.
- `Main`: displays the menu and handles terminal input and messages.

The first version will run locally for one user. It will be checked by adding assignments from different classes, verifying deadline order, marking an assignment as completed, and restarting the program to confirm that both assignments and completion status persist.
