package com.studysync.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SubjectRequestDTO(@NotBlank @Size(max = 100) String name,
                                @Size(max = 500) String description,
                                @Size(max = 20) String color) {}
