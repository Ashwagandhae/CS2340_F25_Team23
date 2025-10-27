import java.util.Set;

public interface TaskManageable {
    boolean addTask(Task task);
    boolean removeTask(Task task);
    Set<Task> getTasks();
    Set<Task> getHighPriorityTasks();
    Set<Task> getTasksByStatus(TaskStatus status);
}