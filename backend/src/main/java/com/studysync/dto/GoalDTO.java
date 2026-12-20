package com.studysync.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record GoalDTO(Long id, String title, String description, LocalDate dueDate,
                      Integer progress, boolean completed, Long subjectId, String subjectName,
                      LocalDateTime createdAt, LocalDateTime updatedAt) {}
