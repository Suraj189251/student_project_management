package MSD.management_student_project.dto;

import lombok.Data;

@Data
public class RegisterRequest {
    private String firstName;
    private String lastName;
    private String email;
    private String password;
    private String userType;
    // Common field from the form
    private String department;

    // Student-specific fields
    private String studentId;
    private String year;
    private String section;
    private String batch;

    // Faculty-specific fields
    private String employeeId;
    private String designation;
}
