package MSD.management_student_project.dto;

import lombok.Data;

@Data
public class StudentRegisterRequest {
    private String firstName;
    private String lastName;
    private String email;
    private String password;
    private String department;

    // Student-specific
    private String studentId;
    private String year;
    private String section;
    private String batch;
}
