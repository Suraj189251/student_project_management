package MSD.management_student_project.repository;

import MSD.management_student_project.entity.StudentProjectProgress;
import MSD.management_student_project.entity.StudentProjectProgressId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StudentProjectProgressRepository extends JpaRepository<StudentProjectProgress, StudentProjectProgressId> {
    Optional<StudentProjectProgress> findByStudentIdAndProjectId(String studentId, Long projectId);
    List<StudentProjectProgress> findByProjectId(Long projectId);
    List<StudentProjectProgress> findByProjectIdAndProgressGreaterThanEqual(Long projectId, int progress);
}
