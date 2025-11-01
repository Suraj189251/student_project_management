package MSD.management_student_project.controller;

import MSD.management_student_project.dto.ProjectDto;
import MSD.management_student_project.dto.ProjectUpdateDto;
import MSD.management_student_project.entity.Project;
import MSD.management_student_project.service.ProjectService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.security.Principal;

@CrossOrigin(origins = "http://localhost:3000",
        allowedHeaders = "*",
        allowCredentials = "true")
@RestController
@RequestMapping("/api/projects")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @GetMapping
    public ResponseEntity<List<Project>> getProjects(Principal principal) {
        String userEmail = principal.getName();
        List<Project> projects = projectService.getVisibleProjectsForUser(userEmail);
        return ResponseEntity.ok(projects);
    }

    @PostMapping
    public ResponseEntity<Project> createProject(@RequestBody ProjectDto projectDto, Principal principal) {
        String userEmail = principal.getName();
        Project created = projectService.createProject(projectDto, userEmail);
        return ResponseEntity.status(201).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Project> updateProject(@PathVariable Long id, @RequestBody ProjectUpdateDto projectUpdateDto, Principal principal) {
        String userEmail = principal.getName();
        Project updated = projectService.updateProject(id, projectUpdateDto, userEmail);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProject(@PathVariable Long id, Principal principal) {
        String userEmail = principal.getName();
        projectService.deleteProject(id, userEmail);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/completed")
    public ResponseEntity<List<String>> getCompletedStudents(@PathVariable Long id, Principal principal) {
        List<String> completed = projectService.getCompletedStudentIds(id);
        return ResponseEntity.ok(completed);
    }
}