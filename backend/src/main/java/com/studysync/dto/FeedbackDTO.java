package com.studysync.dto;

import java.time.LocalDateTime;

public record FeedbackDTO(Long id, String category, String subject, String message, String status,
                          String adminResponse, String submitterName, String submitterEmail,
                          LocalDateTime createdAt, LocalDateTime updatedAt) {}
