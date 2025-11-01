package MSD.management_student_project.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Entity
@Data
@NoArgsConstructor
@IdClass(StudentProjectProgressId.class)
public class StudentProjectProgress {

    @Id
    private String studentId;

    @Id
    private Long projectId;

    private int progress;
    private String status;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "student_project_tasks", joinColumns = {
            @JoinColumn(name = "student_id", referencedColumnName = "studentId"),
            @JoinColumn(name = "project_id", referencedColumnName = "projectId")
    })
    @AttributeOverrides({
            @AttributeOverride(name = "name", column = @Column(name = "task_name")),
            @AttributeOverride(name = "completed", column = @Column(name = "is_completed"))
    })
    private List<ProgressTask> tasks;
}
