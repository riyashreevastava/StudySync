package com.studysync.service;

import com.studysync.dto.*;
import com.studysync.model.*;
import com.studysync.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AnalyticsService {
    private final StudyTaskRepository tasks;
    private final StudySessionRepository sessions;
    private final StudyGoalRepository goals;
    private final QuizAttemptRepository attempts;
    private final SubjectService subjects;
    private final UserSettingsService settings;
    public AnalyticsService(StudyTaskRepository tasks, StudySessionRepository sessions, StudyGoalRepository goals,
                           QuizAttemptRepository attempts, SubjectService subjects, UserSettingsService settings) {
        this.tasks = tasks; this.sessions = sessions; this.goals = goals; this.attempts = attempts; this.subjects = subjects; this.settings = settings;
    }

    @Transactional(readOnly = true)
    public AnalyticsDTO get(User user, LocalDate requestedFrom, LocalDate requestedTo, Long subjectId) {
        UserSettingsDTO preferences = settings.get(user);
        LocalDate to = requestedTo == null ? LocalDate.now() : requestedTo;
        LocalDate from = requestedFrom == null
                ? to.with(TemporalAdjusters.previousOrSame("SUNDAY".equals(preferences.weekStartsOn()) ? DayOfWeek.SUNDAY : DayOfWeek.MONDAY))
                : requestedFrom;
        validateRange(from, to);
        Subject selectedSubject = subjectId == null ? null : subjects.find(subjectId, user);
        String quizSubject = selectedSubject == null ? null : selectedSubject.getName().trim().toLowerCase(Locale.ROOT);
        List<StudyTask> taskRows = tasks.findByUserIdOrderByDueDateAscCreatedAtDesc(user.getId()).stream()
                .filter(t -> inRange(t.getCreatedAt() == null ? null : t.getCreatedAt().toLocalDate(), from, to))
                .filter(t -> subjectId == null || (t.getSubject() != null && subjectId.equals(t.getSubject().getId()))).toList();
        List<StudySession> sessionRows = sessions.findByUserIdOrderByStartedAtDesc(user.getId()).stream()
                .filter(s -> inRange(s.getStartedAt() == null ? null : s.getStartedAt().toLocalDate(), from, to))
                .filter(s -> subjectId == null || (s.getSubject() != null && subjectId.equals(s.getSubject().getId()))).toList();
        List<StudyGoal> goalRows = goals.findByUserIdOrderByDueDateAscCreatedAtDesc(user.getId()).stream()
                .filter(g -> inRange(g.getCreatedAt() == null ? null : g.getCreatedAt().toLocalDate(), from, to))
                .filter(g -> subjectId == null || (g.getSubject() != null && subjectId.equals(g.getSubject().getId()))).toList();
        List<QuizAttempt> quizRows = attempts.findByStudentIdOrderByStartTimeDesc(user.getId()).stream()
                .filter(a -> a.getStatus() == AttemptStatus.COMPLETED && inRange(a.getSubmissionTime() == null ? null : a.getSubmissionTime().toLocalDate(), from, to))
                .filter(a -> quizSubject == null || a.getQuiz().getSubject().trim().toLowerCase(Locale.ROOT).equals(quizSubject)).toList();

        long seconds = sessionRows.stream().filter(s -> "COMPLETED".equals(s.getStatus())).mapToLong(StudySession::getDurationSeconds).sum();
        long todayMinutes = sessionRows.stream().filter(s -> "COMPLETED".equals(s.getStatus()) && LocalDate.now().equals(s.getStartedAt().toLocalDate())).mapToLong(StudySession::getDurationSeconds).sum() / 60;
        List<QuizAttempt> scored = quizRows.stream().filter(a -> a.getScore() != null).toList();
        double average = scored.isEmpty() ? 0 : Math.round(scored.stream().mapToInt(QuizAttempt::getScore).average().orElse(0) * 10.0) / 10.0;
        int best = scored.stream().mapToInt(QuizAttempt::getScore).max().orElse(0);

        Map<LocalDate, long[]> days = new TreeMap<>();
        for (LocalDate date = from; !date.isAfter(to); date = date.plusDays(1)) days.put(date, new long[4]);
        for (StudySession s : sessionRows) if ("COMPLETED".equals(s.getStatus())) days.get(s.getStartedAt().toLocalDate())[0] += s.getDurationSeconds() / 60;
        for (StudySession s : sessionRows) if ("COMPLETED".equals(s.getStatus())) days.get(s.getStartedAt().toLocalDate())[1]++;
        for (StudyTask task : taskRows) if ("COMPLETED".equals(task.getStatus()) && inRange(task.getUpdatedAt().toLocalDate(), from, to)) days.get(task.getUpdatedAt().toLocalDate())[2]++;
        for (QuizAttempt attempt : quizRows) if (attempt.getSubmissionTime() != null) days.get(attempt.getSubmissionTime().toLocalDate())[3]++;
        List<DailyAnalyticsDTO> daily = days.entrySet().stream().map(e -> new DailyAnalyticsDTO(e.getKey(), e.getValue()[0], e.getValue()[1], e.getValue()[2], e.getValue()[3])).toList();

        List<SubjectAnalyticsDTO> subjectStats = subjects.list(user).stream()
                .filter(s -> subjectId == null || subjectId.equals(s.id()))
                .map(s -> {
                    long subjectSeconds = sessionRows.stream().filter(x -> x.getSubject() != null && x.getSubject().getId().equals(s.id()) && "COMPLETED".equals(x.getStatus())).mapToLong(StudySession::getDurationSeconds).sum();
                    long subjectSessions = sessionRows.stream().filter(x -> x.getSubject() != null && x.getSubject().getId().equals(s.id()) && "COMPLETED".equals(x.getStatus())).count();
                    long taskDone = taskRows.stream().filter(x -> "COMPLETED".equals(x.getStatus()) && x.getSubject() != null && x.getSubject().getId().equals(s.id())).count();
                    List<QuizAttempt> subjectAttempts = quizRows.stream().filter(x -> x.getQuiz().getSubject().trim().equalsIgnoreCase(s.name())).filter(x -> x.getScore() != null).toList();
                    double subjectAverage = subjectAttempts.isEmpty() ? 0 : Math.round(subjectAttempts.stream().mapToInt(QuizAttempt::getScore).average().orElse(0) * 10.0) / 10.0;
                    return new SubjectAnalyticsDTO(s.id(), s.name(), subjectSeconds / 60, subjectSessions, taskDone, subjectAttempts.size(), subjectAverage);
                }).collect(Collectors.toList());

        return new AnalyticsDTO(from, to, subjectId, selectedSubject == null ? null : selectedSubject.getName(), seconds / 60,
                sessionRows.stream().filter(s -> "COMPLETED".equals(s.getStatus())).count(), taskRows.size(),
                taskRows.stream().filter(t -> "COMPLETED".equals(t.getStatus())).count(), goalRows.size(),
                goalRows.stream().filter(StudyGoal::isCompleted).count(), quizRows.size(), average, best,
                preferences.dailyStudyGoalMinutes(), todayMinutes, daily, subjectStats);
    }

    public void validateRange(LocalDate from, LocalDate to) {
        if (from == null || to == null || from.isAfter(to)) throw new IllegalArgumentException("Date range is invalid.");
        if (from.isBefore(to.minusDays(365))) throw new IllegalArgumentException("Date range cannot exceed 366 days.");
    }
    private boolean inRange(LocalDate value, LocalDate from, LocalDate to) { return value != null && !value.isBefore(from) && !value.isAfter(to); }
}
