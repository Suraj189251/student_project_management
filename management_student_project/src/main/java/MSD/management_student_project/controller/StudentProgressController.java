package MSD.management_student_project.controller;

import MSD.management_student_project.dto.StudentProgressDto;
import MSD.management_student_project.service.StudentProgressService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/api/progress")
@RequiredArgsConstructor
@CrossOrigin(origins = {"http://localhost:3000", "http://127.0.0.1:5173"},
        allowedHeaders = "*",
        allowCredentials = "true")
public class StudentProgressController {

    private final StudentProgressService progressService;

    @GetMapping("/{projectId}")
    public ResponseEntity<StudentProgressDto> getProgress(
            @PathVariable Long projectId,
            Principal principal) {
        String userEmail = principal.getName();
        return ResponseEntity.ok(progressService.getStudentProgress(userEmail, projectId));
    }

    @PutMapping("/{projectId}")
    public ResponseEntity<StudentProgressDto> updateProgress(
            @PathVariable Long projectId,
            @RequestBody StudentProgressDto progressDto,
            Principal principal) {
        String userEmail = principal.getName();
        return ResponseEntity.ok(progressService.updateStudentProgress(userEmail, projectId, progressDto));
    }
}
