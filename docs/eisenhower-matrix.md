# 2.1: The Eisenhower Matrix and Your MVP

**Project:** Java Command Line Assignment Tracker

**Problem:** Assignments are spread across several classes, and repeatedly checking each course page for deadlines is time-consuming. Students need one place to enter deadlines and see what is due next.

**MVP:** A Java command line application that lets a student add assignments, view upcoming work in deadline order, mark work as completed, and save/load assignments from a local file.

Urgency below refers to whether a feature is needed for version 1.0. Every brainstormed feature appears in exactly one quadrant.

| | Urgent | Not Urgent |
| --- | --- | --- |
| **Important** | **Do - Your MVP**<br>1. Add assignments with a title, class, and valid due date.<br>2. View incomplete assignments in deadline order, earliest first.<br>3. Mark assignments as completed and remove them from the upcoming list.<br>4. Save assignments and completion status to a local file and load them at startup. | **Schedule - For V2.0+**<br>1. Edit or delete previously entered assignments.<br>2. Search assignments and filter them by class.<br>3. Display a separate completed-assignment history.<br>4. Add optional reminders for approaching deadlines.<br>5. Import deadlines from a course platform or calendar. |
| **Not Important** | **Delegate - Use a library**<br>1. Parse and validate dates with Java's java.time.LocalDate and DateTimeFormatter.<br>2. Sort deadlines with Java's Comparator and collection sorting methods.<br>3. Read and write the save file with Java's java.nio.file.Files and Path utilities. | **Delete - Cut it**<br>1. Add points, badges, and a public productivity leaderboard.<br>2. Add social chat and assignment comments between students.<br>3. Build an AI feature that completes homework for the student.<br>4. Add animated terminal mascots and elaborate ASCII art themes. |

## Why these priorities fit the project

**Do:** These four features solve the whole basic problem: enter work from multiple classes, identify the next deadline, finish an assignment, and retain the information between sessions. Without any one of them, the proposed workflow is incomplete.

**Schedule:** Editing, searching, history, reminders, and imports would make the tracker more convenient, but the basic workflow works without them. Course-platform integration also adds external dependencies and complexity that do not belong in the first version.

**Delegate:** Date parsing, sorting algorithms, and low-level file operations are necessary supporting work, but implementing custom versions adds little value to this project. Use the Java standard library for these mechanics while keeping responsibility for assignment behavior and persistence in the application. Here, "not important" means not a priority to build from scratch; these supporting functions still matter to the MVP.

**Delete:** Gamification, social features, automatic homework completion, and elaborate visuals do not help the core deadline-tracking workflow enough to justify their complexity. They are excluded from the project rather than planned for a later release.

## MVP completion check

1. Add at least two assignments from different classes, entering the later deadline first.
2. View upcoming assignments and confirm that the earlier deadline appears first.
3. Close and reopen the program; confirm that both assignments remain available.
4. Mark one assignment as completed; confirm that it disappears from upcoming work.
5. Close and reopen again; confirm that the completion status was saved.

## Submission

The same completed matrix is included as `eisenhower-matrix.pdf` for submission. The Markdown version can also be copied into a Google Doc and exported as a PDF.
