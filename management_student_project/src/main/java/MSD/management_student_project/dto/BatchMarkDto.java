package MSD.management_student_project.dto;

import lombok.Data;

@Data
public class BatchMarkDto {
    private Long projectId;
    private String batchKey;
    private String marks;
    private String comments;
}
