package MSD.management_student_project.entity;

//package com.yourcompany.textutils.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.List;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)

public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

    private String firstName;
    
    private String studentId;
    private String batch;
    private String year;
    private String section;
    private String lastName;
    private String userType; // "student", "faculty", "admin"
    private String role;

    @Transient
    private String token;

    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private StudentProfile studentProfile;

    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private FacultyProfile facultyProfile;

    @OneToMany(mappedBy = "createdBy", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Project> projects;
    
    public String getFullName() {
        return (firstName != null ? firstName : "") + (lastName != null ? " " + lastName : "").trim();
    }

    @OneToMany(mappedBy = "createdBy", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Task> tasks;

    @PrePersist
    public void applyDefaultRole() {
        if (this.role == null || this.role.isBlank()) {
            if ("faculty".equalsIgnoreCase(this.userType)) {
                this.role = "ROLE_FACULTY";
            } else if ("admin".equalsIgnoreCase(this.userType)) {
                this.role = "ROLE_ADMIN";
            } else {
                this.role = "ROLE_STUDENT";
            }
        }
    }
}
