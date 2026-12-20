package com.studysync.service;

import com.studysync.dto.TaskDTO;
import com.studysync.dto.TaskRequestDTO;
import com.studysync.model.*;
import com.studysync.repository.StudyTaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class StudyTaskService {
    private static final Set<String> PRIORITIES = Set.of("LOW", "MEDIUM", "HIGH");
    private static final Set<String> STATUSES = Set.of("TODO", "IN_PROGRESS", "COMPLETED");
    private final StudyTaskRepository tasks;
    private final SubjectService subjects;
    public StudyTaskService(StudyTaskRepository tasks, SubjectService subjects) { this.tasks = tasks; this.subjects = subjects; }

    @Transactional(readOnly = true)
    public List<TaskDTO> list(User user) { return tasks.findByUserIdOrderByDueDateAscCreatedAtDesc(user.getId()).stream().map(this::dto).collect(Collectors.toList()); }

    @Transactional
    public TaskDTO create(User user, TaskRequestDTO req) {
        StudyTask task = new StudyTask(user); apply(task, req, user); return dto(tasks.save(task));
    }

    @Transactional
    public TaskDTO update(Long id, User user, TaskRequestDTO req) {
        StudyTask task = find(id, user); apply(task, req, user); return dto(tasks.save(task));
    }

    @Transactional
    public TaskDTO updateStatus(Long id, User user, String status) {
        StudyTask task = find(id, user); task.setStatus(normalize(status, STATUSES, "status")); return dto(tasks.save(task));
    }

    @Transactional
    public void delete(Long id, User user) { tasks.delete(find(id, user)); }

    @Transactional(readOnly = true)
    public StudyTask find(Long id, User user) { return tasks.findByIdAndUserId(id, user.getId()).orElseThrow(() -> new NoSuchElementException("Task not found.")); }

    private void apply(StudyTask task, TaskRequestDTO req, User user) {
        task.setTitle(req.title().trim()); task.setDescription(req.description() == null || req.description().isBlank() ? null : req.description().trim());
        task.setDueDate(req.dueDate()); task.setPriority(normalize(req.priority() == null ? "MEDIUM" : req.priority(), PRIORITIES, "priority"));
        task.setStatus(normalize(req.status() == null ? "TODO" : req.status(), STATUSES, "status"));
        task.setSubject(req.subjectId() == null ? null : subjects.find(req.subjectId(), user));
    }
    private String normalize(String value, Set<String> allowed, String field) {
        String normalized = value == null ? "" : value.trim().toUpperCase(Locale.ROOT);
        if (!allowed.contains(normalized)) throw new IllegalArgumentException("Invalid task " + field + ".");
        return normalized;
    }
    public TaskDTO toDto(StudyTask t) { return new TaskDTO(t.getId(), t.getTitle(), t.getDescription(), t.getDueDate(), t.getPriority(), t.getStatus(),
            t.getSubject() == null ? null : t.getSubject().getId(), t.getSubject() == null ? null : t.getSubject().getName(), t.getCreatedAt(), t.getUpdatedAt()); }
    private TaskDTO dto(StudyTask t) { return toDto(t); }
}
