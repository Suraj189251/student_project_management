package MSD.management_student_project.dto;

import lombok.Data;

@Data
public class UserProfileDto {
    private String email;
    private String userType; // student or faculty

    private String firstName;
    private String lastName;

    // Student fields
    private String department; // for both roles but stored in respective profile
    private String studentId;
    private String year;
    private String section;

    // Faculty fields
    private String employeeId;
    private String designation;
    private String facultySubject;

    // Optional URLs (not persisted currently)
    private String githubUrl;
    private String linkedinUrl;
}
