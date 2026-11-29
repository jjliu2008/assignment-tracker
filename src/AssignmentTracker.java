import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class AssignmentTracker {
    private final List<Assignment> assignments = new ArrayList<>();

    public Assignment add(String title, String className, LocalDate dueDate) {
        int id = Math.addExact(assignments.stream().mapToInt(Assignment::id).max().orElse(0), 1);
        Assignment assignment = new Assignment(id, title, className, dueDate, false);
        assignments.add(assignment);
        return assignment;
    }
}
