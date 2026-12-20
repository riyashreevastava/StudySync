package com.studysync.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record UserSettingsRequestDTO(@Min(15) @Max(720) Integer dailyStudyGoalMinutes, String weekStartsOn) {}
