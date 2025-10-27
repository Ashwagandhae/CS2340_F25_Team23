import java.time.LocalDate;
import java.util.UUID;

public interface ProjectDetails {
    UUID getId();
    String getName();
    void setName(String name);
    String getDescription();
    void setDescription(String description);
    LocalDate getStartDate();
    void setStartDate(LocalDate startDate);
    LocalDate getEndDate();
    void setEndDate(LocalDate endDate);
}