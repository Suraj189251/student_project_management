package MSD.management_student_project.controller;

import MSD.management_student_project.entity.Document;
import MSD.management_student_project.entity.User;
import MSD.management_student_project.service.DocumentService;
import MSD.management_student_project.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.net.MalformedURLException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Collectors;

@CrossOrigin(origins = "http://localhost:3000",
        allowedHeaders = "*",
        allowCredentials = "true")
@RestController
@RequestMapping("/api/documents")
@RequiredArgsConstructor
public class DocumentController {

    private final DocumentService documentService;
    private final UserService userService;

    @PostMapping("/upload")
    public ResponseEntity<?> uploadDocument(
            @RequestParam("file") MultipartFile file,
            @RequestParam String title,
            @RequestParam(required = false) String description,
            @RequestParam String documentType,
            @RequestParam(required = false) Long projectId,
            @RequestParam(required = false) Long facultyId,
            Authentication authentication) {
        
        User student = userService.findByEmail(authentication.getName())
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        User faculty = null;
        if (facultyId != null) {
            faculty = userService.findById(facultyId)
                .orElseThrow(() -> new RuntimeException("Faculty not found"));
        }
        
        Document document = documentService.uploadDocument(
            file, title, description, documentType, projectId, student, faculty);
            
        return ResponseEntity.ok(document);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Document> getDocument(@PathVariable Long id) {
        Document document = documentService.getDocumentById(id);
        return ResponseEntity.ok(document);
    }

    @GetMapping("/download/{id}")
    public ResponseEntity<Resource> downloadDocument(@PathVariable Long id) throws MalformedURLException {
        Document document = documentService.getDocumentById(id);
        
        Path filePath = Paths.get(document.getFilePath());
        Resource resource = new UrlResource(filePath.toUri());
        
        if (!resource.exists()) {
            throw new RuntimeException("File not found: " + document.getFileName());
        }
        
        return ResponseEntity.ok()
            .contentType(MediaType.APPLICATION_OCTET_STREAM)
            .header(HttpHeaders.CONTENT_DISPOSITION, 
                   "attachment; filename=\"" + document.getFileName() + "\"")
            .body(resource);
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<Document>> getStudentDocuments(
            @PathVariable Long studentId,
            @RequestParam(required = false) String type) {
        
        List<Document> documents;
        if (type != null && !type.isEmpty()) {
            documents = documentService.getStudentDocuments(studentId).stream()
                .filter(doc -> doc.getDocumentType().equalsIgnoreCase(type))
                .collect(Collectors.toList());
        } else {
            documents = documentService.getStudentDocuments(studentId);
        }
        
        return ResponseEntity.ok(documents);
    }

    @GetMapping("/faculty/{facultyId}")
    public ResponseEntity<List<Document>> getFacultyDocuments(
            @PathVariable Long facultyId,
            @RequestParam(required = false) String status) {
        
        List<Document> documents;
        if (status != null && !status.isEmpty()) {
            documents = documentService.getFacultyDocuments(facultyId).stream()
                .filter(doc -> doc.getStatus().equalsIgnoreCase(status))
                .collect(Collectors.toList());
        } else {
            documents = documentService.getFacultyDocuments(facultyId);
        }
        
        return ResponseEntity.ok(documents);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Document> updateDocument(
            @PathVariable Long id,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String feedback,
            Authentication authentication) {
        
        User faculty = userService.findByEmail(authentication.getName())
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        Document updated = documentService.updateDocument(
            id, title, description, status, feedback, faculty);
            
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDocument(
            @PathVariable Long id,
            Authentication authentication) {
        
        User user = userService.findByEmail(authentication.getName())
            .orElseThrow(() -> new RuntimeException("User not found"));
            
        documentService.deleteDocument(id, user);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/can-upload")
    public ResponseEntity<Boolean> canUploadDocument(
            @RequestParam(required = false) Long projectId,
            @RequestParam String documentType,
            Authentication authentication) {
        
        User student = userService.findByEmail(authentication.getName())
            .orElseThrow(() -> new RuntimeException("User not found"));
            
        boolean canUpload = documentService.canUploadDocument(student, projectId, documentType);
        return ResponseEntity.ok(canUpload);
    }
}
