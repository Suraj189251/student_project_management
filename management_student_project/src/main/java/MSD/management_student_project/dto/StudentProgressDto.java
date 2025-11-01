package MSD.management_student_project.dto;

import MSD.management_student_project.entity.ProgressTask;
import lombok.Data;
import java.util.List;

@Data
public class StudentProgressDto {
    private String studentId;
    private Long projectId;
    private int progress;
    private String status;
    private java.util.List<ProgressTask> tasks;
}
