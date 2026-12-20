package com.studysync.dto;

import java.time.LocalDateTime;

public record StudySessionDTO(Long id, String status, LocalDateTime startedAt, LocalDateTime endedAt,
                              long durationSeconds, Long subjectId, String subjectName) {}
