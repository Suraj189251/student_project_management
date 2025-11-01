package MSD.management_student_project.dto;

import lombok.Data;
import java.time.LocalDate;
import java.util.List;

@Data
public class ProjectUpdateDto {
    private String title;
    private String description;
    private LocalDate dueDate;
    private String priority;
    private String subject;
    private java.util.List<String> newTasks;
}
