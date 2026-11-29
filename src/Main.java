import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        System.out.println("Welcome to Assignment Tracker!");
        System.out.println("Keep track of assignments and see what is due next.");
        try (Scanner input = new Scanner(System.in)) {
            runMenu(input, new AssignmentTracker());
        }
    }

    private static void runMenu(Scanner input, AssignmentTracker tracker) {
        while (true) {
            printMenu();
            if (!input.hasNextLine()) {
                System.out.println("\nGoodbye!");
                return;
            }

            String choice = input.nextLine().trim();
            switch (choice) {
                case "1" -> addAssignment(input, tracker);
                case "2" -> showAssignments(tracker.upcoming(), "No upcoming assignments.");
                case "3" -> completeAssignment(input, tracker);
                case "4" -> {
                    System.out.println("Goodbye!");
                    return;
                }
                default -> System.out.println("Invalid choice. Enter a number from 1 to 4.");
            }
        }
    }

    private static void addAssignment(Scanner input, AssignmentTracker tracker) {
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
                Assignment assignment = tracker.add(title, className, dueDate);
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

    private static void completeAssignment(Scanner input, AssignmentTracker tracker) {
        String value = readRequired(input, "Assignment ID: ");
        if (value == null) return;
        try {
            int id = Integer.parseInt(value);
            tracker.complete(id);
            System.out.println("Completed assignment #" + id + ".");
        } catch (NumberFormatException e) {
            System.out.println("Enter a whole-number assignment ID.");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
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
        System.out.print("Choose an option (1-4): ");
    }
}
