import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

public interface TaskOperations {
    UUID getId();
    String getTitle();
    void setTitle(String title);
    String getDescription();
    void setDescription(String description);
    LocalDate getDueDate();
    void setDueDate(LocalDate dueDate);
    TaskStatus getStatus();
    void setStatus(TaskStatus status);
    Priority getPriority();
    void setPriority(Priority priority);
    Optional<TeamMember> getAssignee();
    void assignTo(TeamMember member);
    void unassign();
    boolean isOverdue(LocalDate referenceDate);
    void postponeByDays(long days);
}