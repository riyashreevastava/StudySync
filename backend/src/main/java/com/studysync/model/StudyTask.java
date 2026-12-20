package com.studysync.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "study_tasks", indexes = {
        @Index(name = "idx_task_user_due", columnList = "user_id, due_date"),
        @Index(name = "idx_task_subject", columnList = "subject_id")
})
public class StudyTask {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "user_id", nullable = false) private User user;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "subject_id") private Subject subject;
    @Column(nullable = false, length = 180) private String title;
    @Column(length = 2000) private String description;
    @Column(name = "due_date") private LocalDate dueDate;
    @Column(nullable = false, length = 16) private String priority = "MEDIUM";
    @Column(nullable = false, length = 20) private String status = "TODO";
    @Column(name = "created_at", nullable = false) private LocalDateTime createdAt = LocalDateTime.now();
    @Column(name = "updated_at", nullable = false) private LocalDateTime updatedAt = LocalDateTime.now();
    protected StudyTask() {}
    public StudyTask(User user) { this.user = user; }
    @PreUpdate protected void touch() { updatedAt = LocalDateTime.now(); }
    public Long getId() { return id; }
    public User getUser() { return user; }
    public Subject getSubject() { return subject; }
    public void setSubject(Subject subject) { this.subject = subject; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
