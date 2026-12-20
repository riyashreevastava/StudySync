package com.studysync.service;

import com.studysync.dto.*;
import com.studysync.model.User;
import com.studysync.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class DashboardService {
    private final StudyTaskRepository tasks;
    private final StudySessionRepository sessions;
    private final SubjectRepository subjects;
    private final StudyGoalRepository goals;
    private final StudyTaskService taskService;
    private final StudySessionService sessionService;
    public DashboardService(StudyTaskRepository tasks, StudySessionRepository sessions, SubjectRepository subjects,
                           StudyGoalRepository goals, StudyTaskService taskService, StudySessionService sessionService) {
        this.tasks = tasks; this.sessions = sessions; this.subjects = subjects; this.goals = goals;
        this.taskService = taskService; this.sessionService = sessionService;
    }

    @Transactional(readOnly = true)
    public DashboardDTO get(User user) {
        List<com.studysync.model.StudyTask> allTasks = tasks.findByUserIdOrderByDueDateAscCreatedAtDesc(user.getId());
        List<com.studysync.model.StudySession> allSessions = sessions.findByUserIdOrderByStartedAtDesc(user.getId());
        LocalDate today = LocalDate.now();
        LocalDateTime weekStart = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).atStartOfDay();
        LocalDateTime weekEnd = weekStart.plusDays(7);
        List<com.studysync.model.StudySession> thisWeek = allSessions.stream()
                .filter(s -> !s.getStartedAt().isBefore(weekStart) && s.getStartedAt().isBefore(weekEnd) && "COMPLETED".equals(s.getStatus()))
                .collect(Collectors.toList());
        long studySeconds = thisWeek.stream().mapToLong(com.studysync.model.StudySession::getDurationSeconds).sum();
        List<TaskDTO> upcoming = allTasks.stream().filter(t -> !"COMPLETED".equals(t.getStatus()))
                .sorted((a,b) -> {
                    if (a.getDueDate() == null) return b.getDueDate() == null ? 0 : 1;
                    if (b.getDueDate() == null) return -1;
                    return a.getDueDate().compareTo(b.getDueDate());
                }).limit(5).map(taskService::toDto).collect(Collectors.toList());
        List<StudySessionDTO> recent = allSessions.stream().limit(5).map(sessionService::toDto).collect(Collectors.toList());
        return new DashboardDTO(allTasks.size(), allTasks.stream().filter(t -> !"COMPLETED".equals(t.getStatus())).count(),
                allTasks.stream().filter(t -> "COMPLETED".equals(t.getStatus())).count(),
                allTasks.stream().filter(t -> today.equals(t.getDueDate()) && !"COMPLETED".equals(t.getStatus())).count(),
                studySeconds / 60, thisWeek.size(), subjects.findByUserIdOrderByNameAsc(user.getId()).size(),
                goals.countByUserIdAndCompletedFalse(user.getId()),
                goals.findByUserIdOrderByDueDateAscCreatedAtDesc(user.getId()).stream().filter(com.studysync.model.StudyGoal::isCompleted).count(),
                upcoming, recent);
    }
}
