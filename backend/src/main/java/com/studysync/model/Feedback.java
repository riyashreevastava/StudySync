package com.studysync.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "feedback", indexes = {
        @Index(name = "idx_feedback_user_created", columnList = "user_id, created_at"),
        @Index(name = "idx_feedback_status", columnList = "status")
})
public class Feedback {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "user_id", nullable = false) private User user;
    @Column(nullable = false, length = 24) private String category;
    @Column(nullable = false, length = 160) private String subject;
    @Column(nullable = false, length = 4000) private String message;
    @Column(nullable = false, length = 24) private String status = "OPEN";
    @Column(name = "admin_response", length = 2000) private String adminResponse;
    @Column(name = "created_at", nullable = false) private LocalDateTime createdAt = LocalDateTime.now();
    @Column(name = "updated_at", nullable = false) private LocalDateTime updatedAt = LocalDateTime.now();
    protected Feedback() {}
    public Feedback(User user, String category, String subject, String message) { this.user = user; this.category = category; this.subject = subject; this.message = message; }
    @PreUpdate protected void touch() { updatedAt = LocalDateTime.now(); }
    public Long getId() { return id; }
    public User getUser() { return user; }
    public String getCategory() { return category; }
    public String getSubject() { return subject; }
    public String getMessage() { return message; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getAdminResponse() { return adminResponse; }
    public void setAdminResponse(String adminResponse) { this.adminResponse = adminResponse; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
