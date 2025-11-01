package MSD.management_student_project.repository;

import MSD.management_student_project.entity.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ProjectRepository extends JpaRepository<Project, Long> {
    List<Project> findByOwnerEmail(String ownerEmail);
    List<Project> findByAssigneeTypeAndStudentId(String assigneeType, String studentId);
    List<Project> findByAssigneeTypeAndBatchAndYearAndSection(String assigneeType, String batch, String year, String section);
    List<Project> findByAssigneeType(String assigneeType);
}
