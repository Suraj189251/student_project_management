package MSD.management_student_project.dto;

import lombok.Data;
import java.time.LocalDate;
import java.util.List;

@Data
public class ProjectDto {
    private String title;
    private String description;
    private LocalDate dueDate;
    private String priority;
    private String assigneeType;
    private String studentId;
    private String batch;
    private String year;
    private String section;
    private String subject;
    private java.util.List<String> tasks;
}
