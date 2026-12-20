package com.studysync.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "study_sessions", indexes = {
        @Index(name = "idx_session_user_start", columnList = "user_id, started_at"),
        @Index(name = "idx_session_subject", columnList = "subject_id")
})
public class StudySession {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "user_id", nullable = false) private User user;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "subject_id") private Subject subject;
    @Column(nullable = false, length = 20) private String status = "ACTIVE";
    @Column(name = "started_at", nullable = false) private LocalDateTime startedAt = LocalDateTime.now();
    @Column(name = "active_since") private LocalDateTime activeSince = LocalDateTime.now();
    @Column(name = "ended_at") private LocalDateTime endedAt;
    @Column(name = "duration_seconds", nullable = false) private long durationSeconds = 0;
    protected StudySession() {}
    public StudySession(User user, Subject subject) { this.user = user; this.subject = subject; this.startedAt = LocalDateTime.now(); this.activeSince = startedAt; }
    public Long getId() { return id; }
    public User getUser() { return user; }
    public Subject getSubject() { return subject; }
    public void setSubject(Subject subject) { this.subject = subject; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getStartedAt() { return startedAt; }
    public void setStartedAt(LocalDateTime startedAt) { this.startedAt = startedAt; }
    public LocalDateTime getActiveSince() { return activeSince; }
    public void setActiveSince(LocalDateTime activeSince) { this.activeSince = activeSince; }
    public LocalDateTime getEndedAt() { return endedAt; }
    public void setEndedAt(LocalDateTime endedAt) { this.endedAt = endedAt; }
    public long getDurationSeconds() { return durationSeconds; }
    public void setDurationSeconds(long durationSeconds) { this.durationSeconds = durationSeconds; }
}
