package com.studysync.dto;

import java.time.LocalDateTime;

public record UserSettingsDTO(Integer dailyStudyGoalMinutes, String weekStartsOn, LocalDateTime updatedAt) {}
