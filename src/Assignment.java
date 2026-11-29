import java.time.LocalDate;
import java.util.Objects;

public record Assignment(int id, String title, String className, LocalDate dueDate, boolean completed) {
    public Assignment {
        if (id < 1) {
            throw new IllegalArgumentException("Assignment IDs must be positive.");
        }
        title = Objects.requireNonNull(title).trim();
        className = Objects.requireNonNull(className).trim();
        Objects.requireNonNull(dueDate);
        if (title.isEmpty() || className.isEmpty()) {
            throw new IllegalArgumentException("Title and class cannot be blank.");
        }
    }
}
