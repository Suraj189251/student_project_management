package MSD.management_student_project.service;

import MSD.management_student_project.entity.Document;
import MSD.management_student_project.entity.User;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface DocumentService {
    Document uploadDocument(MultipartFile file, String title, String description, String documentType, 
                          Long projectId, User student, User faculty);
    
    Document updateDocument(Long documentId, String title, String description, String status, String feedback, User faculty);
    
    Document getDocumentById(Long id);
    
    List<Document> getStudentDocuments(Long studentId);
    
    List<Document> getFacultyDocuments(Long facultyId);
    
    List<Document> getDocumentsByStatus(String status);
    
    void deleteDocument(Long documentId, User user);
    
    boolean canUploadDocument(User student, Long projectId, String documentType);
}
