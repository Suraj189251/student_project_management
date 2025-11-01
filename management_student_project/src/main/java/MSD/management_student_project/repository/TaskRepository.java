package MSD.management_student_project.repository;

import MSD.management_student_project.entity.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long> {
    
    // Find tasks assigned to a specific student
    @Query("SELECT t FROM Task t WHERE " +
           "(t.assigneeType = 'STUDENT' AND LOWER(t.studentId) = LOWER(:studentId)) OR " +
           "(t.assigneeType = 'BATCH' AND " +
           " (LOWER(t.batch) = 'all' OR LOWER(t.batch) = LOWER(:batch)) AND " +
           " (t.year IS NULL OR t.year = '' OR t.year = :year) AND " +
           " (t.section IS NULL OR t.section = '' OR LOWER(t.section) = LOWER(:section))" +
           ")")
    List<Task> findTasksForStudent(
        @Param("studentId") String studentId,
        @Param("batch") String batch,
        @Param("year") String year,
        @Param("section") String section
    );
    
    // Find tasks created by a specific user
    List<Task> findByCreatedByEmailOrderByCreatedAtDesc(String email);
    
    // Find tasks by assignee type
    List<Task> findByAssigneeTypeOrderByCreatedAtDesc(String assigneeType);
    
    // Find completed/incomplete tasks
    List<Task> findByCompletedOrderByCreatedAtDesc(boolean completed);
}
