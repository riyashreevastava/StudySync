package com.studysync.dto;

import java.util.List;

public record DashboardDTO(long totalTasks, long pendingTasks, long completedTasks, long dueTodayTasks,
                           long weeklyStudyMinutes, long weeklySessions, long subjectCount,
                           long activeGoals, long completedGoals,
                           List<TaskDTO> upcomingTasks, List<StudySessionDTO> recentSessions) {}
