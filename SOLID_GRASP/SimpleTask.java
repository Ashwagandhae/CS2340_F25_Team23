
import java.time.LocalDate;

public class SimpleTask extends Task {
    public SimpleTask(String title, String description, LocalDate dueDate, Priority priority) {
        super(title, description, dueDate, priority);
    }
}
