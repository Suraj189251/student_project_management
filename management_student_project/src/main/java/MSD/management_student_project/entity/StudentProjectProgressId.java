package MSD.management_student_project.entity;

import java.io.Serializable;
import lombok.Data;

@Data
public class StudentProjectProgressId implements Serializable {
    private String studentId;
    private Long projectId;
}
