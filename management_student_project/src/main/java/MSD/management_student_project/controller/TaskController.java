package MSD.management_student_project.controller;

import MSD.management_student_project.dto.TaskRequestDTO;
import MSD.management_student_project.entity.Task;
import MSD.management_student_project.service.TaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@CrossOrigin(origins = "http://localhost:3000",
        allowedHeaders = "*",
        allowCredentials = "true")
@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;

    /**
     * Get all tasks (for faculty/admin)
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('ROLE_FACULTY', 'ROLE_ADMIN')")
    public ResponseEntity<List<Task>> getAllTasks() {
        List<Task> tasks = taskService.getAllTasks();
        return ResponseEntity.ok(tasks);
    }

    /**
     * Get tasks for current student
     */
    @GetMapping("/my-tasks")
    @PreAuthorize("hasRole('ROLE_STUDENT')")
    public ResponseEntity<List<Task>> getMyTasks(Principal principal) {
        List<Task> tasks = taskService.getTasksForStudent(principal);
        return ResponseEntity.ok(tasks);
    }

    /**
     * Get a single task by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<Task> getTaskById(@PathVariable Long id) {
        return taskService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Create a new task (faculty/admin only)
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('ROLE_FACULTY', 'ROLE_ADMIN')")
    public ResponseEntity<Task> createTask(@RequestBody TaskRequestDTO taskDTO, Principal principal) {
        Task createdTask = taskService.createTask(taskDTO, principal);
        return new ResponseEntity<>(createdTask, HttpStatus.CREATED);
    }

    /**
     * Update an existing task (faculty/admin only)
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ROLE_FACULTY', 'ROLE_ADMIN')")
    public ResponseEntity<Task> updateTask(
            @PathVariable Long id,
            @RequestBody TaskRequestDTO taskDTO) {
        Task updatedTask = taskService.updateTask(id, taskDTO);
        return ResponseEntity.ok(updatedTask);
    }

    /**
     * Toggle task completion status (faculty/admin only)
     */
    @PatchMapping("/{id}/toggle-completion")
    @PreAuthorize("hasAnyRole('ROLE_FACULTY', 'ROLE_ADMIN')")
    public ResponseEntity<Task> toggleTaskCompletion(@PathVariable Long id) {
        Task updatedTask = taskService.toggleTaskCompletion(id);
        return ResponseEntity.ok(updatedTask);
    }

    /**
     * Delete a task (faculty/admin only)
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ROLE_FACULTY', 'ROLE_ADMIN')")
    public ResponseEntity<Void> deleteTask(@PathVariable Long id) {
        taskService.deleteTask(id);
        return ResponseEntity.noContent().build();
    }
}

