package MSD.management_student_project.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Table(name = "faculty_profiles")
@Data
@NoArgsConstructor
public class FacultyProfile {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    @JsonIgnore
    private User user;

    private String department;
    private String employeeId;
    private String designation;
    private String facultySubject;
    private String githubUrl;
    private String linkedinUrl;
}
