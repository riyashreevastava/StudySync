package com.studysync.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record GoalRequestDTO(@NotBlank @Size(max = 180) String title,
                             @Size(max = 1000) String description,
                             LocalDate dueDate,
                             @Min(0) @Max(100) Integer progress,
                             Boolean completed,
                             Long subjectId) {}
