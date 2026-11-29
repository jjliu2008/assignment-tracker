import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        System.out.println("Welcome to Assignment Tracker!");
        System.out.println("Keep track of assignments and see what is due next.");
        if (args.length > 1) {
            System.err.println("Usage: java -cp out Main [save-file]");
            System.exit(1);
        }
        try {
            Path path = Path.of(args.length == 1 ? args[0] : "data/assignments.properties");
            AssignmentStorage storage = new AssignmentStorage(path);
            AssignmentTracker tracker = new AssignmentTracker(storage.load());
            try (Scanner input = new Scanner(System.in)) {
                runMenu(input, tracker, storage);
            }
        } catch (IOException | IllegalArgumentException e) {
            System.err.println("Could not load assignments: " + e.getMessage());
            System.err.println("Startup stopped; the existing save file was not changed.");
            System.exit(1);
        }
    }

    private static void runMenu(Scanner input, AssignmentTracker tracker, AssignmentStorage storage) {
        while (true) {
            printMenu();
            if (!input.hasNextLine()) {
                System.out.println("\nGoodbye!");
                return;
            }

            String choice = input.nextLine().trim();
            switch (choice) {
                case "1" -> addAssignment(input, tracker, storage);
                case "2" -> showAssignments(tracker.upcoming(), "No upcoming assignments.");
                case "3" -> completeAssignment(input, tracker, storage);
                case "4" -> {
                    System.out.println("Goodbye!");
                    return;
                }
                case "5" -> showAssignments(tracker.completed(), "No completed assignments.");
                default -> System.out.println("Invalid choice. Enter a number from 1 to 5.");
            }
        }
    }

    private static void addAssignment(Scanner input, AssignmentTracker tracker, AssignmentStorage storage) {
        String title = readRequired(input, "Title: ");
        if (title == null) return;
        String className = readRequired(input, "Class: ");
        if (className == null) return;
        while (true) {
            String value = readRequired(input, "Due date (YYYY-MM-DD): ");
            if (value == null) return;
            try {
                if (!value.matches("[0-9]{4}-[0-9]{2}-[0-9]{2}")) {
                    throw new DateTimeParseException("Use YYYY-MM-DD", value, 0);
                }
                LocalDate dueDate = LocalDate.parse(value);
                AssignmentTracker updated = new AssignmentTracker(tracker.all());
                Assignment assignment = updated.add(title, className, dueDate);
                if (!saveChange(tracker, updated, storage)) return;
                System.out.println("Added assignment #" + assignment.id() + ": " + assignment.title());
                return;
            } catch (DateTimeParseException e) {
                System.out.println("Invalid date. Enter a real date as YYYY-MM-DD.");
            } catch (ArithmeticException e) {
                System.out.println("No assignment IDs are available.");
                return;
            }
        }
    }

    private static String readRequired(Scanner input, String prompt) {
        while (true) {
            System.out.print(prompt);
            if (!input.hasNextLine()) {
                System.out.println("\nInput ended; action cancelled.");
                return null;
            }
            String value = input.nextLine().trim();
            if (!value.isEmpty()) return value;
            System.out.println("This field cannot be blank.");
        }
    }

    private static void completeAssignment(Scanner input, AssignmentTracker tracker, AssignmentStorage storage) {
        String value = readRequired(input, "Assignment ID: ");
        if (value == null) return;
        try {
            int id = Integer.parseInt(value);
            AssignmentTracker updated = new AssignmentTracker(tracker.all());
            updated.complete(id);
            if (!saveChange(tracker, updated, storage)) return;
            System.out.println("Completed assignment #" + id + ".");
        } catch (NumberFormatException e) {
            System.out.println("Enter a whole-number assignment ID.");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    private static boolean saveChange(AssignmentTracker tracker, AssignmentTracker updated,
                                      AssignmentStorage storage) {
        try {
            storage.save(updated.all());
            tracker.replaceWith(updated);
            return true;
        } catch (IOException e) {
            System.out.println("Could not save assignments: " + e.getMessage());
            System.out.println("The change was not applied. Fix the save location and try again.");
            return false;
        }
    }

    private static void showAssignments(List<Assignment> assignments, String emptyMessage) {
        if (assignments.isEmpty()) {
            System.out.println(emptyMessage);
            return;
        }
        for (Assignment assignment : assignments) {
            System.out.printf("#%d | %s | %s | %s%n", assignment.id(), assignment.dueDate(),
                    assignment.className(), assignment.title());
        }
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("1. Add assignment");
        System.out.println("2. View upcoming assignments");
        System.out.println("3. Mark assignment completed");
        System.out.println("4. Exit");
        System.out.println("5. View completed assignments");
        System.out.print("Choose an option (1-5): ");
    }
}
