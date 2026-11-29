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

A terminal and a text editor or Java IDE are enough for development. The MVP does not require Maven or Gradle because it has no external dependencies.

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

## 2.3: Chunked Build Plan

Each milestone builds on the previous one and corresponds to one meaningful Git commit. The repository and planning documents are already set up; the remaining setup work is preparing the Java application.

1. **Set up the Java environment and starter program.** Create the source directory and a `Main` class that prints a welcome message. Document the compile and run commands. **Check:** compile with `javac` and run with `java` to see the message.

2. **Build the command line menu.** Add a repeating menu with options to add assignments, view upcoming work, mark work completed, and exit. Leave the assignment actions as placeholders for now. **Check:** each choice reaches its placeholder, invalid choices return to the menu, and exit closes the program.

3. **Add assignments in memory.** Create the `Assignment` and `AssignmentTracker` classes. Connect the add option to prompts for title, class, and due date; validate the input, assign a unique ID, and store the assignment in an `ArrayList`. **Check:** add assignments from two classes and confirm that blank fields and impossible dates are rejected without crashing.

4. **Display upcoming assignments in deadline order.** Connect the view option to a list showing each incomplete assignment's ID, title, class, and due date, sorted with the earliest deadline first. Include a message for an empty list. **Check:** enter assignments out of order and confirm that the displayed deadlines are sorted correctly.

5. **Mark assignments as completed.** Let the user select an assignment by ID and update its completion status. Keep the record in memory while excluding it from upcoming work. **Check:** complete one assignment and confirm that the others remain visible; an unknown ID produces a helpful message.

6. **Save and restore assignment data.** Create `AssignmentStorage` using `Properties`, `Files`, and `Path`. Load `data/assignments.properties` at startup and save after additions and completion changes. Handle a missing file as an empty list, report save failures, and stop before overwriting an unreadable or invalid existing file. **Check:** restart after adding and completing assignments, confirm that data and status persist, verify that new IDs remain unique, and try missing and invalid save files.

7. **Verify the complete MVP and finish usage documentation.** Run the full workflow from a fresh data directory: add assignments from multiple classes, view deadlines, restart, complete work, and restart again. Check empty lists and invalid input. Fix any issues found and update the README with prerequisites, commands, menu usage, and the save-file location. **Check:** follow the README from a fresh checkout and complete the workflow successfully.

## Implementation notes

All seven MVP milestones are implemented. The source follows the four components above. Assignment is an immutable Java record; completion replaces the record while preserving its ID. Equal deadlines sort by ID. The CLI accepts an optional save-file path for separate datasets.

Changes are applied to a candidate tracker and saved before the active tracker is replaced, so failed writes leave the requested change unapplied. Saves use UTF-8 and a temporary sibling file, with atomic replacement when supported. Loading validates record fields and rejects invalid existing files before the menu opens. Run one process per save file.

The dependency-free tests/TrackerTests.java checks domain behavior, storage, and the complete CLI workflow using temporary files. See the README for commands.

## Schedule feature: completed-assignment history

Implemented on feature/completed-history after the MVP. Menu option 5 displays completed assignments, sorted by due date and ID, using the same persisted completion status as the MVP. It does not record completion timestamps or modify stored assignments. Existing option 4 still exits. The regression checks cover both the original MVP workflow and history before and after restart.
