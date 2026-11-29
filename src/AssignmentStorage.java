import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.Set;
import java.util.TreeSet;

public class AssignmentStorage {
    private final Path path;

    public AssignmentStorage(Path path) {
        this.path = path.toAbsolutePath();
    }

    public List<Assignment> load() throws IOException {
        if (Files.notExists(path)) return List.of();
        Properties properties = new Properties();
        try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            properties.load(reader);
        } catch (IllegalArgumentException e) {
            throw new IOException("Invalid properties file: " + path, e);
        }
        try {
            Set<Integer> ids = new TreeSet<>();
            for (String key : properties.stringPropertyNames()) {
                if (!key.matches("assignment\\.[1-9][0-9]*\\.(title|class|dueDate|completed)")) {
                    throw new IllegalArgumentException("Unknown record field: " + key);
                }
                ids.add(Integer.parseInt(key.split("\\.")[1]));
            }
            List<Assignment> assignments = new ArrayList<>();
            for (int id : ids) {
                String prefix = "assignment." + id + ".";
                String title = required(properties, prefix + "title");
                String className = required(properties, prefix + "class");
                String date = required(properties, prefix + "dueDate");
                if (!date.matches("[0-9]{4}-[0-9]{2}-[0-9]{2}")) {
                    throw new IllegalArgumentException("Invalid date for assignment " + id);
                }
                String completed = required(properties, prefix + "completed");
                if (!completed.equals("true") && !completed.equals("false")) {
                    throw new IllegalArgumentException("Invalid completion status for assignment " + id);
                }
                assignments.add(new Assignment(id, title, className, LocalDate.parse(date),
                        Boolean.parseBoolean(completed)));
            }
            return assignments;
        } catch (RuntimeException e) {
            throw new IOException("Invalid assignment data in " + path + ": " + e.getMessage(), e);
        }
    }

    private static String required(Properties properties, String key) {
        String value = properties.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Missing or blank field: " + key);
        }
        return value;
    }

    public void save(List<Assignment> assignments) throws IOException {
        Properties properties = new Properties();
        for (Assignment assignment : assignments) {
            String prefix = "assignment." + assignment.id() + ".";
            properties.setProperty(prefix + "title", assignment.title());
            properties.setProperty(prefix + "class", assignment.className());
            properties.setProperty(prefix + "dueDate", assignment.dueDate().toString());
            properties.setProperty(prefix + "completed", Boolean.toString(assignment.completed()));
        }
        Path parent = path.getParent();
        Files.createDirectories(parent);
        Path temporary = Files.createTempFile(parent, "assignments-", ".tmp");
        try {
            try (Writer writer = Files.newBufferedWriter(temporary, StandardCharsets.UTF_8)) {
                properties.store(writer, "Assignment Tracker");
            }
            // Write beside the destination so an interrupted write cannot truncate the old save.
            try {
                Files.move(temporary, path, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temporary, path, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporary);
        }
    }
}
