package MSD.management_student_project.service;

import MSD.management_student_project.dto.StudentProgressDto;
import MSD.management_student_project.entity.ProgressTask;
import MSD.management_student_project.entity.Project;
import MSD.management_student_project.entity.StudentProjectProgress;
import MSD.management_student_project.entity.User;
import MSD.management_student_project.repository.ProjectRepository;
import MSD.management_student_project.repository.StudentProjectProgressRepository;
import MSD.management_student_project.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StudentProgressService {

    private final StudentProjectProgressRepository progressRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;

    public StudentProgressDto getStudentProgress(String userEmail, Long projectId) {
        String studentId = resolveStudentId(userEmail);
        return progressRepository.findByStudentIdAndProjectId(studentId, projectId)
                .map(this::toDto)
                .orElseGet(() -> createDefaultProgress(studentId, projectId));
    }

    public StudentProgressDto updateStudentProgress(String userEmail, Long projectId, StudentProgressDto dto) {
        String studentId = resolveStudentId(userEmail);
        StudentProjectProgress progress = progressRepository.findByStudentIdAndProjectId(studentId, projectId)
                .orElse(new StudentProjectProgress());

        progress.setStudentId(studentId);
        progress.setProjectId(projectId);
        progress.setProgress(dto.getProgress());
        progress.setStatus(dto.getStatus());
        progress.setTasks(dto.getTasks());

        StudentProjectProgress saved = progressRepository.save(progress);
        return toDto(saved);
    }

    private StudentProgressDto createDefaultProgress(String studentId, Long projectId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new RuntimeException("Project not found"));

        StudentProjectProgress newProgress = new StudentProjectProgress();
        newProgress.setStudentId(studentId);
        newProgress.setProjectId(projectId);
        newProgress.setStatus("Not Started");
        newProgress.setProgress(0);
        newProgress.setTasks(project.getTasks().stream()
                .map(taskName -> new ProgressTask(taskName, false))
                .collect(Collectors.toList()));

        return toDto(progressRepository.save(newProgress));
    }

    private StudentProgressDto toDto(StudentProjectProgress progress) {
        StudentProgressDto dto = new StudentProgressDto();
        dto.setStudentId(progress.getStudentId());
        dto.setProjectId(progress.getProjectId());
        dto.setProgress(progress.getProgress());
        dto.setStatus(progress.getStatus());
        dto.setTasks(progress.getTasks());
        return dto;
    }

    private String resolveStudentId(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));
        if (user.getStudentProfile() == null || user.getStudentProfile().getStudentId() == null) {
            throw new RuntimeException("Student profile not found for user: " + userEmail);
        }
        return user.getStudentProfile().getStudentId();
    }
}
