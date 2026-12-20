package com.studysync.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record FeedbackRequestDTO(@NotBlank String category, @NotBlank @Size(max = 160) String subject,
                                 @NotBlank @Size(max = 4000) String message) {}
