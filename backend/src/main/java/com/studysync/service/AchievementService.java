package com.studysync.service;

import com.studysync.dto.AchievementDTO;
import com.studysync.model.*;
import com.studysync.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import java.util.function.ToIntFunction;
import java.util.stream.Collectors;

@Service
public class AchievementService {
    private final AchievementRepository awards;
    private final StudySessionRepository sessions;
    private final StudyTaskRepository tasks;
    private final StudyGoalRepository goals;
    private final QuizAttemptRepository attempts;
    private final UserRepository users;
    public AchievementService(AchievementRepository awards, StudySessionRepository sessions, StudyTaskRepository tasks,
                              StudyGoalRepository goals, QuizAttemptRepository attempts, UserRepository users) {
        this.awards = awards; this.sessions = sessions; this.tasks = tasks; this.goals = goals; this.attempts = attempts; this.users = users;
    }

    @Transactional
    public List<AchievementDTO> evaluate(User principal) {
        User user = users.findByIdForUpdate(principal.getId()).orElseThrow(() -> new NoSuchElementException("User not found."));
        List<StudySession> completedSessions = sessions.findByUserIdOrderByStartedAtDesc(user.getId()).stream().filter(s -> "COMPLETED".equals(s.getStatus())).toList();
        List<StudyTask> completedTasks = tasks.findByUserIdOrderByDueDateAscCreatedAtDesc(user.getId()).stream().filter(t -> "COMPLETED".equals(t.getStatus())).toList();
        List<StudyGoal> completedGoals = goals.findByUserIdOrderByDueDateAscCreatedAtDesc(user.getId()).stream().filter(StudyGoal::isCompleted).toList();
        List<QuizAttempt> quizzes = attempts.findByStudentIdOrderByStartTimeDesc(user.getId()).stream().filter(a -> a.getStatus() == AttemptStatus.COMPLETED).toList();
        long minutes = completedSessions.stream().mapToLong(StudySession::getDurationSeconds).sum() / 60;
        int bestScore = quizzes.stream().filter(q -> q.getScore() != null).mapToInt(QuizAttempt::getScore).max().orElse(0);

        List<Rule> rules = List.of(
                new Rule("FIRST_SESSION", "First Focus", "Complete your first study session.", completedSessions.size(), 1),
                new Rule("FIVE_SESSIONS", "Focus Habit", "Complete five study sessions.", completedSessions.size(), 5),
                new Rule("TEN_HOURS", "Ten Hour Club", "Log ten hours of focused study.", minutes, 600),
                new Rule("FIVE_TASKS", "Task Finisher", "Complete five tasks.", completedTasks.size(), 5),
                new Rule("FIRST_GOAL", "Goal Getter", "Complete your first study goal.", completedGoals.size(), 1),
                new Rule("FIVE_QUIZZES", "Quiz Regular", "Complete five quizzes.", quizzes.size(), 5),
                new Rule("QUIZ_80", "Quiz Ace", "Score at least 80% on a quiz.", bestScore, 80)
        );
        Map<String, Achievement> earned = awards.findByUserIdOrderByUnlockedAtDesc(user.getId()).stream().collect(Collectors.toMap(Achievement::getCode, a -> a, (a,b) -> a));
        for (Rule rule : rules) {
            if (rule.current >= rule.target && !earned.containsKey(rule.code)) {
                Achievement award = awards.save(new Achievement(user, rule.code, rule.title, rule.description));
                earned.put(rule.code, award);
            }
        }
        return rules.stream().map(rule -> {
            Achievement award = earned.get(rule.code);
            return new AchievementDTO(rule.code, rule.title, rule.description, (int)Math.min(rule.current, rule.target), rule.target, award != null, award == null ? null : award.getUnlockedAt());
        }).toList();
    }

    private record Rule(String code, String title, String description, long current, int target) {}
}
