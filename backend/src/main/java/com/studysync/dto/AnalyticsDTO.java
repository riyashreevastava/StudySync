package com.studysync.dto;

import java.time.LocalDate;
import java.util.List;

public record AnalyticsDTO(LocalDate from, LocalDate to, Long subjectId, String subjectName,
                           long studyMinutes, long sessionCount, long tasksCreated, long tasksCompleted,
                           long goalCount, long goalsCompleted, long quizAttempts, double quizAverageScore,
                           int quizBestScore, int dailyStudyGoalMinutes, long todayStudyMinutes,
                           List<DailyAnalyticsDTO> daily, List<SubjectAnalyticsDTO> subjects) {}
