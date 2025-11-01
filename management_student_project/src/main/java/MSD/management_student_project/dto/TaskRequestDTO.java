package MSD.management_student_project.dto;

import MSD.management_student_project.entity.AssigneeType;
import MSD.management_student_project.entity.TaskPriority;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDate;

@Data
public class TaskRequestDTO {
    @NotBlank
    private String title;
    
    private String description;
    private LocalDate dueDate;
    private TaskPriority priority = TaskPriority.MEDIUM;
    
    @NotBlank
    private AssigneeType assigneeType;
    
    // Batch fields
    private String batch;
    private String year;
    private String section;
    
    // Student field
    private String studentId;
}
