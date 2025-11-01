package MSD.management_student_project.service;

import MSD.management_student_project.dto.UserProfileDto;
import MSD.management_student_project.entity.FacultyProfile;
import MSD.management_student_project.entity.StudentProfile;
import MSD.management_student_project.entity.User;
import MSD.management_student_project.repository.FacultyProfileRepository;
import MSD.management_student_project.repository.StudentProfileRepository;
import MSD.management_student_project.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final FacultyProfileRepository facultyProfileRepository;

    public Optional<UserProfileDto> getByEmail(String email) {
        return userRepository.findByEmail(email).map(this::toDto);
    }

    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    public UserProfileDto updateByEmail(String email, UserProfileDto dto) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalStateException("User not found"));

        if (dto.getFirstName() != null) user.setFirstName(dto.getFirstName());
        if (dto.getLastName() != null) user.setLastName(dto.getLastName());
        // Keep userType as-is; do not allow switching roles here

        if ("student".equalsIgnoreCase(user.getUserType())) {
            StudentProfile sp = studentProfileRepository.findByUser(user)
                    .orElseGet(() -> {
                        StudentProfile created = new StudentProfile();
                        created.setUser(user);
                        return created;
                    });
            if (dto.getDepartment() != null) sp.setDepartment(dto.getDepartment());
            if (dto.getStudentId() != null) sp.setStudentId(dto.getStudentId());
            if (dto.getYear() != null) sp.setYear(dto.getYear());
            if (dto.getSection() != null) sp.setSection(dto.getSection());
            if (dto.getGithubUrl() != null) sp.setGithubUrl(dto.getGithubUrl());
            if (dto.getLinkedinUrl() != null) sp.setLinkedinUrl(dto.getLinkedinUrl());
            studentProfileRepository.save(sp);
        } else if ("faculty".equalsIgnoreCase(user.getUserType())) {
            FacultyProfile fp = facultyProfileRepository.findByUser(user)
                    .orElseGet(() -> {
                        FacultyProfile created = new FacultyProfile();
                        created.setUser(user);
                        return created;
                    });
            if (dto.getDepartment() != null) fp.setDepartment(dto.getDepartment());
            if (dto.getEmployeeId() != null) fp.setEmployeeId(dto.getEmployeeId());
            if (dto.getDesignation() != null) fp.setDesignation(dto.getDesignation());
            if (dto.getFacultySubject() != null) fp.setFacultySubject(dto.getFacultySubject());
            if (dto.getGithubUrl() != null) fp.setGithubUrl(dto.getGithubUrl());
            if (dto.getLinkedinUrl() != null) fp.setLinkedinUrl(dto.getLinkedinUrl());
            facultyProfileRepository.save(fp);
        }

        userRepository.save(user);
        return toDto(user);
    }

    private UserProfileDto toDto(User user) {
        UserProfileDto dto = new UserProfileDto();
        dto.setEmail(user.getEmail());
        dto.setUserType(user.getUserType());
        dto.setFirstName(user.getFirstName());
        dto.setLastName(user.getLastName());

        if ("student".equalsIgnoreCase(user.getUserType()) && user.getStudentProfile() != null) {
            StudentProfile sp = user.getStudentProfile();
            dto.setDepartment(sp.getDepartment());
            dto.setStudentId(sp.getStudentId());
            dto.setYear(sp.getYear());
            dto.setSection(sp.getSection());
            dto.setGithubUrl(sp.getGithubUrl());
            dto.setLinkedinUrl(sp.getLinkedinUrl());
        }
        if ("faculty".equalsIgnoreCase(user.getUserType()) && user.getFacultyProfile() != null) {
            FacultyProfile fp = user.getFacultyProfile();
            dto.setDepartment(fp.getDepartment());
            dto.setEmployeeId(fp.getEmployeeId());
            dto.setDesignation(fp.getDesignation());
            dto.setFacultySubject(fp.getFacultySubject());
            dto.setGithubUrl(fp.getGithubUrl());
            dto.setLinkedinUrl(fp.getLinkedinUrl());
        }

        return dto;
    }
}
