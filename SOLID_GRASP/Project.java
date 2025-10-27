import java.time.LocalDate;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

public final class Project implements TaskManageable, TeamManageable, ProjectDetails {
    private final UUID id;
    private String name;
    private String description;
    private LocalDate endDate;
    private LocalDate startDate;
    private final Set<Task> tasks = new LinkedHashSet<>();
    private final Set<TeamMember> members = new LinkedHashSet<>();

    public Project(String name, String description, LocalDate startDate, LocalDate endDate) {
        this.id = UUID.randomUUID();
        this.name = name;
        this.description = description == null ? "" : description;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    public UUID getId() {
        return id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description == null ? "" : description;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = (startDate);
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public boolean addTask(Task task) {
        return tasks.add(task);
    }

    public boolean removeTask(Task task) {
        return tasks.remove(task);
    }

    public Set<Task> getTasks() {
        return Collections.unmodifiableSet(tasks);
    }

    public Set<Task> getHighPriorityTasks() {
        return tasks.stream()
                .filter(t -> t.getPriority() == Priority.High || t.getPriority() == Priority.Critical)
                .collect(Collectors.toUnmodifiableSet());
    }

    public boolean addMember(TeamMember member) {
        return members.add(member);
    }

    public boolean removeMember(TeamMember member) {
        return members.remove(member);
    }

    public Set<Task> getTasksByStatus(TaskStatus status) {
        return tasks.stream()
                .filter(t -> t.getStatus() == (status))
                .collect(Collectors.toUnmodifiableSet());
    }

    public Set<TeamMember> getMembers() {
        return Collections.unmodifiableSet(members);
    }
}
