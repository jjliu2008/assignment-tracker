import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Comparator;

public class AssignmentTracker {
    private final List<Assignment> assignments = new ArrayList<>();

    public Assignment add(String title, String className, LocalDate dueDate) {
        int id = Math.addExact(assignments.stream().mapToInt(Assignment::id).max().orElse(0), 1);
        Assignment assignment = new Assignment(id, title, className, dueDate, false);
        assignments.add(assignment);
        return assignment;
    }
    public List<Assignment> upcoming() {
        return assignments.stream()
                .filter(assignment -> !assignment.completed())
                .sorted(Comparator.comparing(Assignment::dueDate).thenComparingInt(Assignment::id))
                .toList();
    }
    public void complete(int id) {
        for (int index = 0; index < assignments.size(); index++) {
            Assignment assignment = assignments.get(index);
            if (assignment.id() == id) {
                if (assignment.completed()) {
                    throw new IllegalArgumentException("Assignment #" + id + " is already completed.");
                }
                assignments.set(index, new Assignment(id, assignment.title(), assignment.className(),
                        assignment.dueDate(), true));
                return;
            }
        }
        throw new IllegalArgumentException("No assignment with ID " + id + ".");
    }
}
