package com.studysync.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "user_settings", uniqueConstraints = @UniqueConstraint(name = "uk_settings_user", columnNames = "user_id"))
public class UserSettings {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @OneToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "user_id", nullable = false) private User user;
    @Column(name = "daily_study_goal_minutes", nullable = false) private Integer dailyStudyGoalMinutes = 120;
    @Column(name = "week_starts_on", nullable = false, length = 10) private String weekStartsOn = "MONDAY";
    @Column(name = "updated_at", nullable = false) private LocalDateTime updatedAt = LocalDateTime.now();
    protected UserSettings() {}
    public UserSettings(User user) { this.user = user; }
    @PreUpdate protected void touch() { updatedAt = LocalDateTime.now(); }
    public Long getId() { return id; }
    public User getUser() { return user; }
    public Integer getDailyStudyGoalMinutes() { return dailyStudyGoalMinutes; }
    public void setDailyStudyGoalMinutes(Integer value) { dailyStudyGoalMinutes = value; }
    public String getWeekStartsOn() { return weekStartsOn; }
    public void setWeekStartsOn(String value) { weekStartsOn = value; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
