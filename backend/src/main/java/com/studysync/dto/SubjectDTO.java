package com.studysync.dto;

import java.time.LocalDateTime;

public record SubjectDTO(Long id, String name, String description, String color,
                         long taskCount, long sessionCount, long goalCount, LocalDateTime createdAt) {}
