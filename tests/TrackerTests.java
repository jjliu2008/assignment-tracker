import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class TrackerTests {
    private static int checks;

    public static void main(String[] args) throws Exception {
        Path temporary = Files.createTempDirectory("assignment-tracker-tests-");
        try {
            testTracker();
            testStorage(temporary);
            testWorkflow(temporary);
            testHistory(temporary);
            System.out.println("Passed " + checks + " checks.");
        } finally {
            try (var paths = Files.walk(temporary)) {
                for (Path path : paths.sorted(Comparator.reverseOrder()).toList()) {
                    Files.deleteIfExists(path);
                }
            }
        }
    }

    private static void testTracker() {
        AssignmentTracker tracker = new AssignmentTracker();
        check(tracker.upcoming().isEmpty(), "New tracker is empty");
        tracker.add("Later", "CS", LocalDate.of(2026, 12, 10));
        tracker.add("Earlier", "Math", LocalDate.of(2026, 12, 1));
        tracker.add("Same date", "English", LocalDate.of(2026, 12, 1));
        check(tracker.upcoming().stream().map(Assignment::id).toList().equals(List.of(2, 3, 1)),
                "Sort by deadline and then ID");
        tracker.complete(2);
        check(tracker.upcoming().stream().map(Assignment::id).toList().equals(List.of(3, 1)),
                "Completion removes only the selected assignment from upcoming work");
        check(tracker.all().size() == 3 && tracker.all().get(1).completed(), "Keep completed records");
        expectInvalid(() -> tracker.complete(2));
        expectInvalid(() -> tracker.complete(99));
        expectInvalid(() -> tracker.add(" ", "CS", LocalDate.now()));
        expectInvalid(() -> new AssignmentTracker(List.of(tracker.all().get(0), tracker.all().get(0))));
        AssignmentTracker restored = new AssignmentTracker(tracker.all());
        check(restored.add("New", "CS", LocalDate.now()).id() == 4, "IDs continue after restore");
    }

    private static void testStorage(Path temporary) throws Exception {
        Path file = temporary.resolve("storage/assignments.properties");
        AssignmentStorage storage = new AssignmentStorage(file);
        check(storage.load().isEmpty(), "Missing file loads empty");
        Assignment assignment = new Assignment(7, "Essay = : \\ caf\u00e9 \u4e2d\u6587", "CS 193",
                LocalDate.of(2028, 2, 29), true);
        storage.save(List.of(assignment));
        check(storage.load().equals(List.of(assignment)), "Round trip Unicode, escaping, leap date and status");
        storage.save(List.of(assignment, new Assignment(8, "Lab", "CS", LocalDate.now(), false)));
        check(storage.load().size() == 2, "Replace an existing save");
        String record = "assignment.1.title=Essay\nassignment.1.class=CS\n"
                + "assignment.1.dueDate=2026-12-01\nassignment.1.completed=false\n";
        for (String corrupt : List.of("unknown=1", "assignment.1.title=Incomplete",
                record.replace("2026-12-01", "2026-02-30"),
                record.replace("false", "maybe"), record.replace("assignment.1", "assignment.0"),
                record.replace("Essay", " "), record.replace("Essay", "\\uZZZZ"))) {
            Files.writeString(file, corrupt);
            byte[] before = Files.readAllBytes(file);
            try {
                storage.load();
                throw new AssertionError("Corrupt data accepted: " + corrupt);
            } catch (IOException expected) {
                check(Arrays.equals(before, Files.readAllBytes(file)), "Invalid load preserves original bytes");
            }
        }
        storage.save(List.of());
        check(storage.load().isEmpty(), "Empty save round trip");
    }

    private static void testWorkflow(Path temporary) throws Exception {
        Path file = temporary.resolve("workflow/assignments.properties");
        Result first = run(file, "2\n1\n\nLater\n \nCS\n2026-02-30\n2026-2-03\n2026-12-10\n"
                + "1\nEarlier\nMath\n2026-12-01\n2\n3\n1\n4\n");
        check(first.code() == 0 && first.output().contains("No upcoming assignments."), "Empty list works");
        check(count(first.output(), "cannot be blank") == 2, "Blank title and class retry");
        check(count(first.output(), "Invalid date.") == 2, "Impossible and malformed dates retry");
        check(first.output().indexOf("#2 |") < first.output().indexOf("#1 |"), "CLI sorts deadlines");
        check(first.output().contains("Completed assignment #1."), "CLI completes assignment");
        Result second = run(file, "2\n1\nNew\nEnglish\n2026-12-02\n3\n1\n3\n99\n3\nabc\n"
                + "3\n9999999999999999\nhello\n0\n\n4\n");
        check(second.code() == 0 && second.output().contains("#2 | 2026-12-01 | Math | Earlier")
                && !second.output().contains("#1 |"), "Restart restores completion and remaining assignments");
        check(second.output().contains("Added assignment #3: New"), "CLI IDs remain unique after restart");
        check(second.output().contains("already completed") && second.output().contains("No assignment with ID 99"),
                "Repeated and unknown completion IDs are handled");
        check(count(second.output(), "whole-number") == 2, "Non-numeric and overflow IDs are handled");
        check(count(second.output(), "Invalid choice.") == 3, "Invalid menu choices retry");
        check(run(file, "").code() == 0, "EOF exits cleanly");
        int records = new AssignmentStorage(file).load().size();
        check(run(file, "1\nInterrupted\n").code() == 0
                && new AssignmentStorage(file).load().size() == records, "EOF during add saves no partial record");
        check(!run(file, "4\n1\n").output().contains("Title:"), "Exit ignores remaining input");
        Path corrupt = temporary.resolve("invalid.properties");
        Files.writeString(corrupt, "unexpected=1");
        Result failed = run(corrupt, "1\n");
        check(failed.code() == 1 && failed.output().contains("Startup stopped")
                && Files.readString(corrupt).equals("unexpected=1"), "CLI refuses to overwrite corrupt file");
        check(run(temporary, "4\n").code() == 1, "Directory cannot be loaded as a file");
        Path blocked = temporary.resolve("blocked");
        Files.writeString(blocked, "Parent is a file");
        Result unsaved = run(blocked.resolve("assignments.properties"),
                "1\nUnsaved\nCS\n2026-12-01\n2\n4\n");
        check(unsaved.code() == 0 && unsaved.output().contains("change was not applied")
                && unsaved.output().contains("No upcoming assignments."), "Failed save rolls back in-memory add");
    }

    private static void testHistory(Path temporary) throws Exception {
        AssignmentTracker tracker = new AssignmentTracker();
        check(tracker.completed().isEmpty(), "New tracker has no completed history");
        tracker.add("Later", "CS", LocalDate.of(2026, 12, 10));
        tracker.add("Earlier", "Math", LocalDate.of(2026, 12, 1));
        tracker.add("Still upcoming", "English", LocalDate.of(2026, 12, 2));
        tracker.complete(1);
        tracker.complete(2);
        check(tracker.completed().stream().map(Assignment::id).toList().equals(List.of(2, 1)),
                "History includes only completed work in due-date order");
        check(tracker.upcoming().size() == 1 && tracker.upcoming().get(0).id() == 3,
                "History does not change the upcoming list");
        Path file = temporary.resolve("history/assignments.properties");
        Result initial = run(file, "5\n1\nFinished\nCS\n2026-12-01\n1\nPending\nMath\n2026-12-02\n3\n1\n5\n2\n4\n");
        check(initial.code() == 0 && initial.output().contains("No completed assignments."),
                "CLI displays empty history");
        check(initial.output().contains("#1 | 2026-12-01 | CS | Finished")
                && initial.output().contains("#2 | 2026-12-02 | Math | Pending"),
                "CLI displays completed history and upcoming work");
        Result restored = run(file, "5\n4\n");
        check(restored.code() == 0 && restored.output().contains("#1 | 2026-12-01 | CS | Finished")
                && !restored.output().contains("#2 |"), "Completed history survives restart and excludes pending work");
        check(new AssignmentStorage(file).load().size() == 2, "History viewing preserves all records");
    }

    private static Result run(Path file, String input) throws Exception {
        String java = Path.of(System.getProperty("java.home"), "bin", "java").toString();
        Process process = new ProcessBuilder(java, "-cp", System.getProperty("java.class.path"),
                "Main", file.toString()).redirectErrorStream(true).start();
        try (var stream = process.getOutputStream()) {
            stream.write(input.getBytes(StandardCharsets.UTF_8));
        }
        if (!process.waitFor(10, TimeUnit.SECONDS)) {
            process.destroyForcibly();
            throw new AssertionError("CLI did not finish");
        }
        return new Result(process.exitValue(), new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8));
    }

    private static int count(String text, String part) {
        return (text.length() - text.replace(part, "").length()) / part.length();
    }

    private static void expectInvalid(Runnable action) {
        try {
            action.run();
            throw new AssertionError("Expected invalid operation to be rejected");
        } catch (IllegalArgumentException expected) {
            checks++;
        }
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
        checks++;
    }

    private record Result(int code, String output) {
    }
}
