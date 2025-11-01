package MSD.management_student_project.service;

import MSD.management_student_project.dto.ProjectDto;
import MSD.management_student_project.dto.ProjectUpdateDto;
import MSD.management_student_project.entity.Project;
import MSD.management_student_project.entity.User;
import MSD.management_student_project.entity.ProgressTask;
import MSD.management_student_project.entity.StudentProjectProgress;
import MSD.management_student_project.repository.ProjectRepository;
import MSD.management_student_project.repository.UserRepository;
import MSD.management_student_project.repository.StudentProjectProgressRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final StudentProjectProgressRepository progressRepository;

    public List<Project> getVisibleProjectsForUser(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if ("faculty".equalsIgnoreCase(user.getUserType()) || "admin".equalsIgnoreCase(user.getUserType())) {
            return projectRepository.findByOwnerEmail(userEmail);
        } else if ("student".equalsIgnoreCase(user.getUserType())) {
            // Normalize student attributes
            String sId = user.getStudentProfile() != null ? safeLower(user.getStudentProfile().getStudentId()) : null;
            String sBatch = user.getStudentProfile() != null ? norm(user.getStudentProfile().getBatch()) : null;
            String sYear = user.getStudentProfile() != null ? digits(user.getStudentProfile().getYear()) : null;
            String sSec = user.getStudentProfile() != null ? norm(user.getStudentProfile().getSection()) : null;

            // Direct student assignments: case-insensitive studentId match
            List<Project> directAll = projectRepository.findByAssigneeType("student");
            List<Project> directAssignments = directAll.stream()
                    .filter(p -> safeLower(p.getStudentId()) != null && sId != null && safeLower(p.getStudentId()).equals(sId))
                    .collect(Collectors.toList());

            // Batch assignments: treat "All"/null/blank as wildcard; year/section wildcards when null/blank
            List<Project> batchAll = projectRepository.findByAssigneeType("batch");
            List<Project> batchAssignments = batchAll.stream().filter(p -> {
                String pBatch = norm(p.getBatch());
                String pYear = digits(p.getYear());
                String pSec = norm(p.getSection());

                boolean batchOk = isBlank(pBatch) || isAll(pBatch) || (sBatch != null && pBatch.equals(sBatch));
                boolean yearOk = isBlank(pYear) || (sYear != null && pYear.equals(sYear));
                boolean secOk = isBlank(pSec) || (sSec != null && pSec.equals(sSec));
                return batchOk && yearOk && secOk;
            }).collect(Collectors.toList());

            return Stream.concat(directAssignments.stream(), batchAssignments.stream())
                    .collect(Collectors.toList());
        }

        return List.of();
    }

    private static String safeLower(String s) {
        return s == null ? null : s.toLowerCase();
    }

    private static String norm(String s) {
        if (s == null) return null;
        String r = s.toLowerCase().replaceAll("[^a-z0-9]", "");
        return r;
    }

    private static String digits(String s) {
        if (s == null) return null;
        String r = s.replaceAll("[^0-9]", "");
        return r;
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }

    private static boolean isAll(String s) {
        return "all".equalsIgnoreCase(s);
    }

    public Project createProject(ProjectDto projectDto, String userEmail) {
        User creator = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("Creator not found"));

        Project project = new Project();
        project.setTitle(projectDto.getTitle());
        project.setDescription(projectDto.getDescription());
        project.setDueDate(projectDto.getDueDate());
        project.setPriority(projectDto.getPriority());
        project.setAssigneeType(projectDto.getAssigneeType());
        project.setStudentId(projectDto.getStudentId());
        project.setBatch(projectDto.getBatch());
        project.setYear(projectDto.getYear());
        project.setSection(projectDto.getSection());
        project.setSubject(projectDto.getSubject());
        project.setTasks(projectDto.getTasks());

        project.setStatus("Not Started");
        project.setCreatedAt(LocalDateTime.now());
        project.setOwnerEmail(creator.getEmail());
        project.setCreatedBy(creator);

        return projectRepository.save(project);
    }

    public void deleteProject(Long projectId, String userEmail) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new RuntimeException("Project not found"));
        if (!userEmail.equals(project.getOwnerEmail())) {
            throw new SecurityException("User is not authorized to delete this project");
        }
        projectRepository.deleteById(projectId);
    }

    @Transactional
    public Project updateProject(Long projectId, ProjectUpdateDto dto, String userEmail) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new RuntimeException("Project not found"));

        if (!userEmail.equals(project.getOwnerEmail())) {
            throw new SecurityException("User not authorized to update this project");
        }

        project.setTitle(dto.getTitle());
        project.setDescription(dto.getDescription());
        project.setDueDate(dto.getDueDate());
        project.setPriority(dto.getPriority());
        project.setSubject(dto.getSubject());

        if (dto.getNewTasks() != null && !dto.getNewTasks().isEmpty()) {
            List<String> current = project.getTasks();
            if (current == null) {
                current = new ArrayList<>();
            }
            for (String t : dto.getNewTasks()) {
                if (!current.contains(t)) {
                    current.add(t);
                }
            }
            project.setTasks(current);
            syncNewTasksToStudents(projectId, dto.getNewTasks());
        }

        return projectRepository.save(project);
    }

    private void syncNewTasksToStudents(Long projectId, List<String> newTasks) {
        List<StudentProjectProgress> all = progressRepository.findByProjectId(projectId);
        for (StudentProjectProgress prog : all) {
            List<ProgressTask> tasks = prog.getTasks();
            List<String> names = tasks.stream().map(ProgressTask::getName).collect(Collectors.toList());
            for (String nt : newTasks) {
                if (!names.contains(nt)) {
                    tasks.add(new ProgressTask(nt, false));
                }
            }
            long completed = tasks.stream().filter(ProgressTask::isCompleted).count();
            int pct = tasks.isEmpty() ? 0 : (int) Math.round((completed * 100.0) / tasks.size());
            prog.setProgress(pct);
            prog.setStatus(deriveStatus(pct));
            progressRepository.save(prog);
        }
    }

    public List<String> getCompletedStudentIds(Long projectId) {
        return progressRepository.findByProjectIdAndProgressGreaterThanEqual(projectId, 100)
                .stream()
                .map(StudentProjectProgress::getStudentId)
                .collect(Collectors.toList());
    }

    private String deriveStatus(int progress) {
        if (progress >= 100) return "Completed";
        if (progress > 0) return "In Progress";
        return "Not Started";
    }
}

