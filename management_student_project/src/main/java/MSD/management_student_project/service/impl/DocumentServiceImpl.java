package MSD.management_student_project.service.impl;

import MSD.management_student_project.entity.Document;
import MSD.management_student_project.entity.Project;
import MSD.management_student_project.entity.User;
import MSD.management_student_project.exception.ResourceNotFoundException;
import MSD.management_student_project.repository.DocumentRepository;
import MSD.management_student_project.repository.ProjectRepository;
import MSD.management_student_project.service.DocumentService;
import MSD.management_student_project.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DocumentServiceImpl implements DocumentService {

    private final DocumentRepository documentRepository;
    private final ProjectRepository projectRepository;
    private final NotificationService notificationService;

    @Value("${app.upload.dir:uploads}")
    private String uploadDir;

    @Override
    @Transactional
    public Document uploadDocument(MultipartFile file, String title, String description, String documentType,
                                 Long projectId, User student, User faculty) {
        try {
            // Create upload directory if it doesn't exist
            Path uploadPath = Paths.get(uploadDir);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            // Generate unique file name
            String originalFileName = file.getOriginalFilename();
            String fileExtension = "";
            if (originalFileName != null && originalFileName.contains(".")) {
                fileExtension = originalFileName.substring(originalFileName.lastIndexOf("."));
            }
            String fileName = UUID.randomUUID() + fileExtension;
            Path filePath = uploadPath.resolve(fileName);

            // Save file to disk
            Files.copy(file.getInputStream(), filePath);

            // Create and save document record
            Document document = new Document();
            document.setTitle(title);
            document.setDescription(description);
            document.setFileName(originalFileName);
            document.setFileType(file.getContentType());
            document.setFileSize(file.getSize());
            document.setFilePath(filePath.toString());
            document.setDocumentType(documentType);
            document.setStudent(student);
            document.setFaculty(faculty);
            
            if (projectId != null) {
                Project project = projectRepository.findById(projectId)
                    .orElseThrow(() -> new ResourceNotFoundException("Project not found"));
                document.setProject(project);
            }

            Document savedDoc = documentRepository.save(document);
            
            // Notify faculty about the new document
            if (faculty != null) {
                notificationService.notifyForNewDocument(savedDoc);
            }
            
            return savedDoc;
        } catch (IOException e) {
            throw new RuntimeException("Failed to upload file: " + e.getMessage(), e);
        }
    }

    @Override
    @Transactional
    public Document updateDocument(Long documentId, String title, String description, 
                                 String status, String feedback, User faculty) {
        Document document = documentRepository.findById(documentId)
            .orElseThrow(() -> new ResourceNotFoundException("Document not found"));
        
        if (title != null) document.setTitle(title);
        if (description != null) document.setDescription(description);
        if (status != null) document.setStatus(status);
        if (feedback != null) document.setFeedback(feedback);
        
        if (status != null && !status.equals(document.getStatus())) {
            document.setStatus(status);
            document.setReviewedAt(java.time.LocalDateTime.now());
            
            // Notify student about document status change
            notificationService.notifyForDocumentStatusChange(document);
        }
        
        return documentRepository.save(document);
    }

    @Override
    public Document getDocumentById(Long id) {
        return documentRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Document not found"));
    }

    @Override
    public List<Document> getStudentDocuments(Long studentId) {
        return documentRepository.findByStudentIdOrderByUploadedAtDesc(studentId);
    }

    @Override
    public List<Document> getFacultyDocuments(Long facultyId) {
        return documentRepository.findByFacultyIdOrderByUploadedAtDesc(facultyId);
    }

    @Override
    public List<Document> getDocumentsByStatus(String status) {
        return documentRepository.findByStatusOrderByUploadedAtDesc(status);
    }

    @Override
    @Transactional
    public void deleteDocument(Long documentId, User user) {
        Document document = documentRepository.findById(documentId)
            .orElseThrow(() -> new ResourceNotFoundException("Document not found"));
        
        // Only allow deletion by the document owner or admin
        if (!document.getStudent().getId().equals(user.getId()) && 
            !user.getUserType().equals("ADMIN")) {
            throw new SecurityException("Not authorized to delete this document");
        }
        
        try {
            // Delete file from storage
            if (document.getFilePath() != null) {
                Files.deleteIfExists(Paths.get(document.getFilePath()));
            }
            // Delete database record
            documentRepository.delete(document);
        } catch (IOException e) {
            throw new RuntimeException("Failed to delete document file", e);
        }
    }

    @Override
    public boolean canUploadDocument(User student, Long projectId, String documentType) {
        if (projectId == null) {
            return true; // Allow non-project related documents
        }
        return !documentRepository.existsByStudentAndProjectAndDocumentType(
            student, 
            projectRepository.findById(projectId).orElse(null), 
            documentType
        );
    }
}
