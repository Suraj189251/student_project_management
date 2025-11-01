package MSD.management_student_project.entity;

public enum UserRole {
    ROLE_STUDENT,
    ROLE_FACULTY,
    ROLE_ADMIN;

    public String getAuthority() {
        return name();
    }
}
