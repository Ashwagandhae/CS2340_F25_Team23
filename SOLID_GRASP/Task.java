
import java.time.LocalDate;

import java.util.Optional;
import java.util.UUID;

public abstract class Task implements TaskOperations {
    private final UUID id;
    private String title;
    private String description;
    private LocalDate dueDate;
    private TaskStatus status;
    private Priority priority;
    private TeamMember assignee;

    protected Task(String title, String description, LocalDate dueDate, Priority priority) {
        this.id = UUID.randomUUID();
        this.title = title;
        this.description = description == null ? "" : description;
        this.dueDate = dueDate;
        this.priority = priority == null ? Priority.Medium : priority;
        this.status = TaskStatus.Todo;
    }

    public boolean isOverdue(LocalDate referenceDate) {
        return status != TaskStatus.Done && dueDate.isBefore(referenceDate);
    }

    public UUID getId() {
        return id;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description == null ? "" : description;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public void setStatus(TaskStatus status) {
        this.status = status;
    }

    public Priority getPriority() {
        return priority;
    }

    public void setPriority(Priority priority) {
        this.priority = priority;
    }

    public Optional<TeamMember> getAssignee() {
        return Optional.ofNullable(assignee);
    }

    public void assignTo(TeamMember member) {
        this.assignee = member;
    }

    public void unassign() {
        this.assignee = null;
    }

    public void postponeByDays(long days) {
        if (days <= 0)
            return;
        this.dueDate = this.dueDate.plusDays(days);
    }

    @Override
    public String toString() {
        return String.format("Task{id=%s, title='%s', status=%s, priority=%s}", id, title, status, priority);
    }
}
