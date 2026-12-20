package com.studysync.dto;

import java.time.LocalDate;

public record DailyAnalyticsDTO(LocalDate date, long studyMinutes, long sessions, long tasksCompleted, long quizzesTaken) {}
