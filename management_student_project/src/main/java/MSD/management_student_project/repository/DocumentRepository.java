package MSD.management_student_project.repository;

import MSD.management_student_project.entity.Document;
import MSD.management_student_project.entity.User;
import MSD.management_student_project.entity.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DocumentRepository extends JpaRepository<Document, Long> {
    List<Document> findByStudentIdOrderByUploadedAtDesc(Long studentId);
    List<Document> findByFacultyIdOrderByUploadedAtDesc(Long facultyId);
    List<Document> findByStatusOrderByUploadedAtDesc(String status);
    List<Document> findByStudentIdAndDocumentTypeOrderByUploadedAtDesc(Long studentId, String documentType);
    List<Document> findByFacultyIdAndStatusOrderByUploadedAtDesc(Long facultyId, String status);
    boolean existsByStudentAndProjectAndDocumentType(User student, Project project, String documentType);
}
