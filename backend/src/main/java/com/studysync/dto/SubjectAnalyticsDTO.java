package com.studysync.dto;

public record SubjectAnalyticsDTO(Long subjectId, String subjectName, long studyMinutes, long sessions,
                                  long tasksCompleted, long quizAttempts, double quizAverageScore) {}
