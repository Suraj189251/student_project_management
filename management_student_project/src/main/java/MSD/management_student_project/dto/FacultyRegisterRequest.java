package MSD.management_student_project.dto;

import lombok.Data;

@Data
public class FacultyRegisterRequest {
    private String firstName;
    private String lastName;
    private String email;
    private String password;
    private String department;

    // Faculty-specific
    private String employeeId;
    private String designation;
}
