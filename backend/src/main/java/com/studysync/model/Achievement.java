package com.studysync.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "achievements", uniqueConstraints = @UniqueConstraint(name = "uk_achievement_user_code", columnNames = {"user_id", "code"}),
        indexes = @Index(name = "idx_achievement_user", columnList = "user_id"))
public class Achievement {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "user_id", nullable = false) private User user;
    @Column(nullable = false, length = 40) private String code;
    @Column(nullable = false, length = 100) private String title;
    @Column(nullable = false, length = 500) private String description;
    @Column(name = "unlocked_at", nullable = false) private LocalDateTime unlockedAt = LocalDateTime.now();
    protected Achievement() {}
    public Achievement(User user, String code, String title, String description) { this.user = user; this.code = code; this.title = title; this.description = description; }
    public Long getId() { return id; }
    public User getUser() { return user; }
    public String getCode() { return code; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public LocalDateTime getUnlockedAt() { return unlockedAt; }
}
