package MSD.management_student_project.service;

import MSD.management_student_project.dto.TaskRequestDTO;
import MSD.management_student_project.entity.Task;
import MSD.management_student_project.entity.User;
import MSD.management_student_project.entity.AssigneeType;
import MSD.management_student_project.entity.TaskPriority;
import MSD.management_student_project.exception.ResourceNotFoundException;
import MSD.management_student_project.repository.TaskRepository;
import MSD.management_student_project.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.Principal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    /**
     * Get all tasks (for faculty/admin)
     */
    public List<Task> getAllTasks() {
        return taskRepository.findAll();
    }

    /**
     * Get tasks for the current student
     */
    public List<Task> getTasksForStudent(Principal principal) {
        User student = getUserByPrincipal(principal);
        return taskRepository.findTasksForStudent(
            student.getStudentId() != null ? student.getStudentId() : "",
            student.getBatch() != null ? student.getBatch() : "",
            student.getYear() != null ? student.getYear() : "",
            student.getSection() != null ? student.getSection() : ""
        );
    }

    /**
     * Create a new task (faculty/admin only)
     */
    @Transactional
    public Task createTask(TaskRequestDTO dto, Principal principal) {
        User creator = getUserByPrincipal(principal);
        
        // Validation
        if (dto.getAssigneeType() == AssigneeType.BATCH) {
            if (dto.getBatch() == null || dto.getBatch().isBlank() ||
                dto.getYear() == null || dto.getYear().isBlank() ||
                dto.getSection() == null || dto.getSection().isBlank()) {
                throw new IllegalArgumentException("Batch, Year, and Section are required for batch assignment.");
            }
        } else if (dto.getAssigneeType() == AssigneeType.STUDENT) {
            if (dto.getStudentId() == null || dto.getStudentId().isBlank()) {
                throw new IllegalArgumentException("Student ID is required for student assignment.");
            }
        }

        Task task = mapDtoToTask(dto);
        task.setCreatedBy(creator);
        task.setCreatedByEmail(creator.getEmail());
        
        Task savedTask = taskRepository.save(task);
        
        // Notify assigned users
        notificationService.notifyForNewTask(savedTask);
        
        return savedTask;
    }

    /**
     * Update an existing task (faculty/admin only)
     */
    @Transactional
    public Task updateTask(Long id, TaskRequestDTO dto) {
        Task task = taskRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));
        
        // Update task fields
        task.setTitle(dto.getTitle());
        task.setDescription(dto.getDescription());
        task.setDueDate(dto.getDueDate());
        task.setPriority(dto.getPriority());
        task.setAssigneeType(dto.getAssigneeType());
        
        if (dto.getAssigneeType() == AssigneeType.BATCH) {
            task.setBatch(dto.getBatch());
            task.setYear(dto.getYear());
            task.setSection(dto.getSection());
            task.setStudentId(null);
        } else {
            task.setStudentId(dto.getStudentId());
            task.setBatch(null);
            task.setYear(null);
            task.setSection(null);
        }
        
        return taskRepository.save(task);
    }

    /**
     * Toggle task completion status (faculty/admin only)
     */
    @Transactional
    public Task toggleTaskCompletion(Long id) {
        Task task = taskRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));
        
        task.setCompleted(!task.isCompleted());
        Task updatedTask = taskRepository.save(task);
        
        // Notify about status change
        notificationService.notifyForTaskStatusChange(updatedTask);
        
        return updatedTask;
    }

    /**
     * Delete a task (faculty/admin only)
     */
    @Transactional
    public void deleteTask(Long id) {
        Task task = taskRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));
        
        // Add to recycle bin logic could go here
        // binService.addToBin(ownerKey, task);
        
        taskRepository.delete(task);
    }

    // Helper method to get the current user
    private User getUserByPrincipal(Principal principal) {
        if (principal == null) {
            throw new AccessDeniedException("User not authenticated");
        }
        return userRepository.findByEmail(principal.getName())
            .orElseThrow(() -> new AccessDeniedException("User not found"));
    }

    // Map DTO to Task entity
    private Task mapDtoToTask(TaskRequestDTO dto) {
        Task task = new Task();
        task.setTitle(dto.getTitle());
        task.setDescription(dto.getDescription());
        task.setDueDate(dto.getDueDate());
        task.setPriority(dto.getPriority());
        task.setAssigneeType(dto.getAssigneeType());
        
        if (dto.getAssigneeType() == AssigneeType.BATCH) {
            task.setBatch(dto.getBatch() != null ? dto.getBatch() : "All");
            task.setYear(dto.getYear());
            task.setSection(dto.getSection());
        } else {
            task.setStudentId(dto.getStudentId());
        }
        
        return task;
    }
    
    // Keep the existing methods for backward compatibility
    public Task saveTask(Task task) {
        return taskRepository.save(task);
    }
    
    public Optional<Task> findById(Long id) {
        return taskRepository.findById(id);
    }
    
    public boolean existsById(Long id) {
        return taskRepository.existsById(id);
    }
}

