package MSD.management_student_project.entity;

//package com.yourcompany.textutils.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Table(name = "projects")
@Data
@NoArgsConstructor
public class Project {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    private String description;
    private int progress;
    private LocalDate dueDate;
    private String priority;
    private String status;
    private String assignedTo;

    private String assigneeType;
    private String studentId;
    private String batch;
    private String year;
    private String section;
    private String subject;

    private LocalDateTime createdAt;
    private String ownerEmail;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "project_tasks", joinColumns = @JoinColumn(name = "project_id"))
    @Column(name = "task_name")
    private List<String> tasks;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by_user_id")
    @JsonIgnore
    private User createdBy;
}

