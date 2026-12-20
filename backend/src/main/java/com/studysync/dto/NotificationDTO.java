package com.studysync.dto;

import java.time.LocalDateTime;

public class NotificationDTO {
    private Long id;
    private String title;
    private String message;
    private String targetPath;
    private LocalDateTime createdAt;
    private boolean read;

    public NotificationDTO() {}

    public NotificationDTO(Long id, String title, String message, String targetPath,
                           LocalDateTime createdAt, boolean read) {
        this.id = id;
        this.title = title;
        this.message = message;
        this.targetPath = targetPath;
        this.createdAt = createdAt;
        this.read = read;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getMessage() { return message; }
    public String getTargetPath() { return targetPath; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public boolean isRead() { return read; }
}
