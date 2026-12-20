package com.studysync.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record TaskRequestDTO(@NotBlank @Size(max = 180) String title,
                            @Size(max = 2000) String description,
                            LocalDate dueDate,
                            String priority,
                            String status,
                            Long subjectId) {}
