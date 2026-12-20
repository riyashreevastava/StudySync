package com.studysync.service;

import com.studysync.dto.GoalDTO;
import com.studysync.dto.GoalRequestDTO;
import com.studysync.model.*;
import com.studysync.repository.StudyGoalRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

@Service
public class StudyGoalService {
    private final StudyGoalRepository goals;
    private final SubjectService subjects;
    public StudyGoalService(StudyGoalRepository goals, SubjectService subjects) { this.goals = goals; this.subjects = subjects; }

    @Transactional(readOnly = true)
    public List<GoalDTO> list(User user) { return goals.findByUserIdOrderByDueDateAscCreatedAtDesc(user.getId()).stream().map(this::dto).collect(Collectors.toList()); }
    @Transactional
    public GoalDTO create(User user, GoalRequestDTO req) { StudyGoal g = new StudyGoal(user); apply(g, req, user); return dto(goals.save(g)); }
    @Transactional
    public GoalDTO update(Long id, User user, GoalRequestDTO req) { StudyGoal g = find(id, user); apply(g, req, user); return dto(goals.save(g)); }
    @Transactional
    public GoalDTO progress(Long id, User user, Integer progress) {
        if (progress == null || progress < 0 || progress > 100) throw new IllegalArgumentException("Progress must be between 0 and 100.");
        StudyGoal g = find(id, user); g.setProgress(progress); g.setCompleted(progress == 100); return dto(goals.save(g));
    }
    @Transactional
    public GoalDTO complete(Long id, User user) { StudyGoal g = find(id, user); g.setCompleted(true); g.setProgress(100); return dto(goals.save(g)); }
    @Transactional
    public void delete(Long id, User user) { goals.delete(find(id, user)); }
    @Transactional(readOnly = true)
    public StudyGoal find(Long id, User user) { return goals.findByIdAndUserId(id, user.getId()).orElseThrow(() -> new NoSuchElementException("Goal not found.")); }

    private void apply(StudyGoal g, GoalRequestDTO req, User user) {
        g.setTitle(req.title().trim()); g.setDescription(req.description() == null || req.description().isBlank() ? null : req.description().trim());
        g.setDueDate(req.dueDate()); g.setSubject(req.subjectId() == null ? null : subjects.find(req.subjectId(), user));
        int progress = req.progress() == null ? 0 : req.progress();
        if (progress < 0 || progress > 100) throw new IllegalArgumentException("Progress must be between 0 and 100.");
        boolean completed = Boolean.TRUE.equals(req.completed()) || progress == 100;
        g.setCompleted(completed); g.setProgress(completed ? 100 : progress);
    }
    private GoalDTO dto(StudyGoal g) { return new GoalDTO(g.getId(), g.getTitle(), g.getDescription(), g.getDueDate(), g.getProgress(), g.isCompleted(),
            g.getSubject() == null ? null : g.getSubject().getId(), g.getSubject() == null ? null : g.getSubject().getName(), g.getCreatedAt(), g.getUpdatedAt()); }
}
