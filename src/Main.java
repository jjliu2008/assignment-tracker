import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        System.out.println("Welcome to Assignment Tracker!");
        System.out.println("Keep track of assignments and see what is due next.");
        try (Scanner input = new Scanner(System.in)) {
            runMenu(input);
        }
    }

    private static void runMenu(Scanner input) {
        while (true) {
            printMenu();
            if (!input.hasNextLine()) {
                System.out.println("\nGoodbye!");
                return;
            }

            String choice = input.nextLine().trim();
            switch (choice) {
                case "1" -> System.out.println("Adding assignments is coming in milestone 3.");
                case "2" -> System.out.println("Viewing upcoming assignments is coming in milestone 4.");
                case "3" -> System.out.println("Marking assignments completed is coming in milestone 5.");
                case "4" -> {
                    System.out.println("Goodbye!");
                    return;
                }
                default -> System.out.println("Invalid choice. Enter a number from 1 to 4.");
            }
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
