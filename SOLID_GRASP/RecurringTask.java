
import java.time.LocalDate;
import java.time.Period;
import java.util.Objects;

public class RecurringTask extends Task {
    private final Period recurrence;

    public RecurringTask(String title, String description, LocalDate dueDate, Priority priority, Period recurrence) {
        super(title, description, dueDate, priority);
        this.recurrence = recurrence;
    }

    public LocalDate nextDueDate() {
        return getDueDate().plus(recurrence);
    }

    public void advanceOne() {
        setDueDate(getDueDate().plus(recurrence));
    }
}
