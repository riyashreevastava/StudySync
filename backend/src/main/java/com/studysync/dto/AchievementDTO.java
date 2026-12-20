package com.studysync.dto;

import java.time.LocalDateTime;

public record AchievementDTO(String code, String title, String description, int progress, int target,
                             boolean earned, LocalDateTime unlockedAt) {}
