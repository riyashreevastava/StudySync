package com.studysync.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record TaskDTO(Long id, String title, String description, LocalDate dueDate,
                      String priority, String status, Long subjectId, String subjectName,
                      LocalDateTime createdAt, LocalDateTime updatedAt) {}
