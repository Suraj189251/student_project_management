package MSD.management_student_project.repository;

import MSD.management_student_project.entity.BatchMark;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BatchMarkRepository extends JpaRepository<BatchMark, Long> {
    Optional<BatchMark> findTopByProjectIdAndBatchKeyOrderByCreatedAtDesc(Long projectId, String batchKey);
}
