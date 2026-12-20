package com.studysync.service;

import com.studysync.dto.ReportDataDTO;
import com.studysync.dto.SubjectAnalyticsDTO;
import com.studysync.model.*;
import com.studysync.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ReportService {
    private static final Set<String> TYPES = Set.of("SUMMARY", "TASKS", "SESSIONS", "GOALS", "QUIZZES");
    private final StudyTaskRepository tasks;
    private final StudySessionRepository sessions;
    private final StudyGoalRepository goals;
    private final QuizAttemptRepository attempts;
    private final SubjectService subjects;
    private final AnalyticsService analytics;
    public ReportService(StudyTaskRepository tasks, StudySessionRepository sessions, StudyGoalRepository goals,
                         QuizAttemptRepository attempts, SubjectService subjects, AnalyticsService analytics) {
        this.tasks = tasks; this.sessions = sessions; this.goals = goals; this.attempts = attempts; this.subjects = subjects; this.analytics = analytics;
    }

    @Transactional(readOnly = true)
    public ReportDataDTO generate(User user, String rawType, LocalDate from, LocalDate to, Long subjectId) {
        String type = rawType == null ? "SUMMARY" : rawType.trim().toUpperCase(Locale.ROOT);
        if (!TYPES.contains(type)) throw new IllegalArgumentException("Choose Summary, Tasks, Sessions, Goals, or Quizzes.");
        analytics.validateRange(from, to);
        Subject subject = subjectId == null ? null : subjects.find(subjectId, user);
        List<Map<String, Object>> rows = new ArrayList<>();
        Map<String, String> summary = new LinkedHashMap<>();
        if (type.equals("SUMMARY")) {
            var a = analytics.get(user, from, to, subjectId);
            summary.put("Study minutes", Long.toString(a.studyMinutes()));
            summary.put("Completed sessions", Long.toString(a.sessionCount()));
            summary.put("Tasks created", Long.toString(a.tasksCreated()));
            summary.put("Tasks completed", Long.toString(a.tasksCompleted()));
            summary.put("Goals completed", a.goalsCompleted() + " / " + a.goalCount());
            summary.put("Quiz attempts", Long.toString(a.quizAttempts()));
            summary.put("Average quiz score", String.format(Locale.ROOT, "%.1f%%", a.quizAverageScore()));
            summary.put("Best quiz score", a.quizBestScore() + "%");
            for (SubjectAnalyticsDTO s : a.subjects()) rows.add(row("subject", s.subjectName(), "studyMinutes", s.studyMinutes(), "sessions", s.sessions(), "tasksCompleted", s.tasksCompleted(), "quizAttempts", s.quizAttempts(), "quizAverageScore", s.quizAverageScore()));
        } else if (type.equals("TASKS")) {
            for (StudyTask t : tasks.findByUserIdOrderByDueDateAscCreatedAtDesc(user.getId())) {
                if (!between(t.getCreatedAt().toLocalDate(), from, to) || !subjectMatches(t.getSubject(), subjectId)) continue;
                rows.add(row("title", t.getTitle(), "subject", t.getSubject() == null ? "" : t.getSubject().getName(), "dueDate", t.getDueDate() == null ? "" : t.getDueDate(), "priority", t.getPriority(), "status", t.getStatus(), "createdAt", t.getCreatedAt()));
            }
            summary.put("Tasks in report", Integer.toString(rows.size()));
        } else if (type.equals("SESSIONS")) {
            for (StudySession s : sessions.findByUserIdOrderByStartedAtDesc(user.getId())) {
                if (!between(s.getStartedAt().toLocalDate(), from, to) || !subjectMatches(s.getSubject(), subjectId)) continue;
                rows.add(row("date", s.getStartedAt(), "subject", s.getSubject() == null ? "Independent study" : s.getSubject().getName(), "status", s.getStatus(), "durationMinutes", s.getDurationSeconds() / 60));
            }
            summary.put("Sessions in report", Integer.toString(rows.size()));
        } else if (type.equals("GOALS")) {
            for (StudyGoal g : goals.findByUserIdOrderByDueDateAscCreatedAtDesc(user.getId())) {
                if (!between(g.getCreatedAt().toLocalDate(), from, to) || !subjectMatches(g.getSubject(), subjectId)) continue;
                rows.add(row("title", g.getTitle(), "subject", g.getSubject() == null ? "" : g.getSubject().getName(), "dueDate", g.getDueDate() == null ? "" : g.getDueDate(), "progress", g.getProgress(), "completed", g.isCompleted()));
            }
            summary.put("Goals in report", Integer.toString(rows.size()));
        } else {
            for (QuizAttempt q : attempts.findByStudentIdOrderByStartTimeDesc(user.getId())) {
                if (q.getStatus() != AttemptStatus.COMPLETED || q.getSubmissionTime() == null || !between(q.getSubmissionTime().toLocalDate(), from, to)) continue;
                if (subject != null && !q.getQuiz().getSubject().equalsIgnoreCase(subject.getName())) continue;
                rows.add(row("quiz", q.getQuiz().getTitle(), "subject", q.getQuiz().getSubject(), "score", q.getScore(), "completedAt", q.getSubmissionTime(), "durationMinutes", q.getTimeSpentSeconds() == null ? 0 : q.getTimeSpentSeconds() / 60));
            }
            summary.put("Quiz attempts in report", Integer.toString(rows.size()));
        }
        return new ReportDataDTO(type, from, to, summary, rows);
    }

    public byte[] toCsv(ReportDataDTO report) {
        StringBuilder csv = new StringBuilder();
        csv.append("Report,").append(escape(report.type())).append("\r\nFrom,").append(report.from()).append("\r\nTo,").append(report.to()).append("\r\n\r\nSummary,Value\r\n");
        report.summary().forEach((key, value) -> csv.append(escape(key)).append(',').append(escape(value)).append("\r\n"));
        csv.append("\r\n");
        if (report.rows().isEmpty()) return csv.append("No records for selected filters\r\n").toString().getBytes(java.nio.charset.StandardCharsets.UTF_8);
        List<String> columns = new ArrayList<>(report.rows().get(0).keySet());
        csv.append(columns.stream().map(this::escape).collect(Collectors.joining(","))).append("\r\n");
        for (Map<String, Object> row : report.rows()) csv.append(columns.stream().map(c -> escape(row.get(c))).collect(Collectors.joining(","))).append("\r\n");
        return csv.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8);
    }

    private boolean between(LocalDate date, LocalDate from, LocalDate to) { return date != null && !date.isBefore(from) && !date.isAfter(to); }
    private boolean subjectMatches(Subject subject, Long subjectId) { return subjectId == null || (subject != null && subjectId.equals(subject.getId())); }
    private Map<String,Object> row(Object... pairs) { Map<String,Object> m = new LinkedHashMap<>(); for(int i=0;i<pairs.length;i+=2) m.put((String)pairs[i], pairs[i+1]); return m; }
    private String escape(Object value) { String s = value == null ? "" : value.toString(); return "\"" + s.replace("\"", "\"\"") + "\""; }
}
