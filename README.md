# Assignment Tracker

A Java command line application in development to help college students track assignments across multiple classes.

## The Problem

As a college student, I have assignments across several classes, and checking each course page for deadlines gets repetitive. I want a simple assignment tracker where I can enter deadlines and see what is due next.

## Proposed solution

I will build a Java command line assignment tracker that lets users add assignments with due dates, view them in deadline order, and mark them as completed. It will save assignments to a file so they remain available after the program closes.

## Current progress

Milestones 1 and 2 of the [chunked build plan](docs/design-doc.md#23-chunked-build-plan) are complete: the program compiles, prints a welcome message, and displays a repeating interactive menu. Assignment actions currently display placeholders; assignment tracking and file storage are planned and are not implemented yet.

## How It Works

The current program starts in `Main.main`, prints a welcome message, and reads menu choices with `Scanner`. Options 1 through 3 display a message about their upcoming milestone and return to the menu. Invalid choices show an error and let the user try again. Option 4 or the end of terminal input exits cleanly. No data file is created yet.

![Current program: Main displays the menu and reads terminal input, repeats after actions or invalid choices, and exits on option 4 or end of input](docs/system-diagram.svg)

The planned structure has `Main` handling input, `AssignmentTracker` managing assignments, and `AssignmentStorage` saving and loading records. The diagram will be updated as those components are built.

## Tech stack

- Java, JDK 17 or newer.
- Java standard library; no external dependencies, Maven, or Gradle required.
- `javac` and `java` for compiling and running; Git and GitHub for version control.
- Planned storage: `data/assignments.properties`, using Java's `Properties` and file utilities.
- Planned data source: manual terminal input; no network or API keys needed.

## Setup and run

Install a JDK version 17 or newer and Git. Confirm that both Java commands are available:

```text
javac -version
java -version
```

Clone the repository and enter it:

```text
git clone https://github.com/jjliu2008/assignment-tracker.git
cd assignment-tracker
```

The repository is currently private, so cloning requires an account with access. The project overview requires a public repository for final grading.

Compile and run from the repository root. These commands work in PowerShell, macOS, and Linux terminals:

```text
javac --release 17 -d out src/Main.java
java -cp out Main
```

`javac` creates the `out` directory for compiled classes. Build output is excluded from Git.

### Example run

Run `java -cp out Main`. Enter `1` to try the add-assignment placeholder, then `4` to exit. The numbers after each prompt below are user input.

Output:

```text
Welcome to Assignment Tracker!
Keep track of assignments and see what is due next.

1. Add assignment
2. View upcoming assignments
3. Mark assignment completed
4. Exit
Choose an option (1-4): 1
Adding assignments is coming in milestone 3.

1. Add assignment
2. View upcoming assignments
3. Mark assignment completed
4. Exit
Choose an option (1-4): 4
Goodbye!
```

## Roadmap

- [x] Complete the project proposal, Eisenhower Matrix, tech stack, and chunked build plan.
- [x] 1. Set up Java and verify the starter program.
- [x] 2. Build the repeating command line menu and validate menu choices.
- [ ] 3. Add assignments in memory with title, class, date validation, and unique IDs.
- [ ] 4. Display incomplete assignments in deadline order.
- [ ] 5. Mark assignments as completed by ID.
- [ ] 6. Save and restore assignments using a local properties file.
- [ ] 7. Verify the full MVP workflow and finish usage documentation.
- [ ] After the MVP: build completed-assignment history from the Schedule quadrant on a feature branch, verify it and the original MVP, then merge.
- [ ] Record and link the video walkthrough and prepare the public repository for grading.

## Demo

Video walkthrough: pending. The current menu output is shown above; add the video link when the working project is ready.

## Version 1.0: Minimum Viable Product

- Add an assignment with a title, class, and valid due date.
- View incomplete assignments in deadline order, with the earliest deadline first.
- Mark an assignment as completed so it no longer appears in the upcoming list.
- Save assignments and completion status to a local file and load them when the program starts.

The MVP is complete when a student can add assignments for multiple classes, close and reopen the program without losing them, see what is due next, and mark finished work as completed.

## Project planning

- [Design doc: MVP and tech stack](docs/design-doc.md)
- [Eisenhower Matrix (Markdown)](docs/eisenhower-matrix.md)
- [Eisenhower Matrix (PDF for submission)](docs/eisenhower-matrix.pdf)

The matrix includes the MVP, future improvements, work delegated to libraries, and features cut from scope. Implementation currently includes the Java starter program and interactive menu.
