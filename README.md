# Assignment Tracker

A Java command line application that helps college students track deadlines across multiple classes.

## The Problem

Assignments are spread across several classes, and checking every course page for deadlines gets repetitive. This tracker gives students one place to enter assignments, see what is due next, and mark finished work completed.

## Current progress

The seven MVP milestones are complete. Adding assignments, viewing upcoming work, completing assignments, and saving/loading data work end-to-end. Completed-assignment history is also implemented as the Schedule-quadrant feature.

## How It Works

`Main` reads terminal input with `Scanner`. `AssignmentTracker` manages immutable `Assignment` records and sorts upcoming and completed views by deadline, then by ID for equal dates. `AssignmentStorage` loads and saves records in a UTF-8 properties file.

![Assignment Tracker system diagram](docs/system-diagram.svg)

At startup, the program loads existing assignments. Adding or completing work saves a proposed change before updating the in-memory tracker. Storage writes to a temporary file beside the destination, then replaces the save file (using an atomic move where supported).

## Tech stack

- Java, JDK 17 or newer.
- Java standard library: `Scanner`, `LocalDate`, collections, `Properties`, and file utilities.
- `javac` and `java`; no external dependencies, Maven, Gradle, network access, or API keys required.
- Git and GitHub for version control.
- Manual user input and local storage at `data/assignments.properties`.

## Setup and run

Install JDK 17 or newer and Git, then check both Java commands:

```text
javac -version
java -version
```

Clone and enter the repository:

```text
git clone https://github.com/jjliu2008/assignment-tracker.git
cd assignment-tracker
```

The repository is currently private, so cloning requires access. The project overview requires a public repository for final grading.

Compile and run from the repository root in PowerShell, macOS, or Linux:

```text
javac --release 17 -d out src/*.java
java -cp out Main
```

The compiler creates `out/`, which is excluded from Git. No data file is needed on the first run. The program creates the data directory and save file after the first successful change.

To use a different save file:

```text
java -cp out Main data/practice.properties
```

Quote the path if it contains spaces. Relative paths are resolved from the current working directory.

## Usage

| Option | Action |
| --- | --- |
| 1 | Add an assignment: enter a nonblank title, class, and real due date as `YYYY-MM-DD`. |
| 2 | View incomplete assignments, earliest deadline first. |
| 3 | Mark an assignment completed using the ID shown in the list. |
| 4 | Exit. |
| 5 | View completed assignments in deadline order. |

Dates track calendar days without times or time zones. Past deadlines are accepted and remain visible until completed. Blank fields and invalid dates prompt again. Invalid menu choices, non-numeric IDs, unknown IDs, and already completed IDs display helpful messages. Ending input exits cleanly; an unfinished add does not create a record.

### Example workflow

Start with an unused save path, choose option 1 twice, and enter these assignments:

| Title | Class | Due date |
| --- | --- | --- |
| Essay draft | English 101 | 2026-12-10 |
| Lab report | CS 193 | 2026-12-01 |

The program reports `Added assignment #1: Essay draft` and `Added assignment #2: Lab report`. Choose option 2 to see:

```text
#2 | 2026-12-01 | CS 193 | Lab report
#1 | 2026-12-10 | English 101 | Essay draft
```

Choose option 3, enter `2`, and see `Completed assignment #2.`. Option 2 now shows only the essay. Exit with option 4 and restart with the same save path: the essay remains upcoming, and the lab remains completed. Choose option 5 to see the completed lab separately. History uses the original due date, not a completion timestamp. New IDs continue above the highest saved ID.

## Data and errors

- Personal records in `data/` are excluded from Git; back up that folder to retain your assignments.
- A missing save file means an empty tracker. An existing file with invalid fields, dates, or completion status, or a file that cannot be read, stops startup with exit code 1 before it can be overwritten.
- A failed save prints an error and leaves the requested change unapplied. Fix the path or permissions and try again.
- This is a local, single-user program. Run one instance per save file; simultaneous writers are not supported.
- Editing, deleting, reminders, and calendar imports are future work.

## Verification

Compile and run the dependency-free checks:

```text
javac --release 17 -d out src/*.java tests/TrackerTests.java
java -cp out TrackerTests
```

The checks cover the full CLI workflow, deadline ordering and ties, input errors, restart persistence, Unicode/escaped fields, corrupt-file protection, failed-save handling, and completed-history behavior before and after restart. Tests use temporary files and do not touch your assignment data. You should see `Passed 43 checks.`.

## Roadmap

- [x] Complete the proposal, Eisenhower Matrix, tech stack, and chunked build plan.
- [x] 1. Set up Java and verify the starter program.
- [x] 2. Build the repeating command line menu and validate menu choices.
- [x] 3. Add assignments in memory with validated fields and unique IDs.
- [x] 4. Display incomplete assignments in deadline order.
- [x] 5. Mark assignments as completed by ID.
- [x] 6. Save and restore assignments using a local properties file.
- [x] 7. Verify the complete MVP workflow and finish usage documentation.
- [x] After the MVP: build completed-assignment history from the Schedule quadrant on a feature branch, verify it and the original MVP, then merge.
- [ ] Record and link the video walkthrough and prepare the public repository for grading.

## Demo

Video walkthrough: pending. Add the recorded walkthrough link before submission.

## Project planning

- [Design doc and seven-step build plan](docs/design-doc.md)
- [Eisenhower Matrix](docs/eisenhower-matrix.md)
- [Original matrix PDF for submission](docs/eisenhower-matrix.pdf)
