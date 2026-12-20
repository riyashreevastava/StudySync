package com.studysync.service;

import com.studysync.dto.SubjectDTO;
import com.studysync.dto.SubjectRequestDTO;
import com.studysync.model.Subject;
import com.studysync.model.User;
import com.studysync.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class SubjectService {
    private static final Pattern COLOR = Pattern.compile("^#[0-9a-fA-F]{6}$");
    private final SubjectRepository subjects;
    private final StudyTaskRepository tasks;
    private final StudySessionRepository sessions;
    private final StudyGoalRepository goals;

    public SubjectService(SubjectRepository subjects, StudyTaskRepository tasks, StudySessionRepository sessions, StudyGoalRepository goals) {
        this.subjects = subjects; this.tasks = tasks; this.sessions = sessions; this.goals = goals;
    }

    @Transactional(readOnly = true)
    public List<SubjectDTO> list(User user) { return subjects.findByUserIdOrderByNameAsc(user.getId()).stream().map(s -> dto(s, user)).collect(Collectors.toList()); }

    @Transactional
    public SubjectDTO create(User user, SubjectRequestDTO req) {
        String name = req.name().trim();
        if (subjects.existsByUserIdAndNameIgnoreCase(user.getId(), name)) throw new IllegalArgumentException("A subject with this name already exists.");
        Subject s = new Subject(user, name, clean(req.description()), color(req.color()));
        return dto(subjects.save(s), user);
    }

    @Transactional
    public SubjectDTO update(Long id, User user, SubjectRequestDTO req) {
        Subject s = find(id, user);
        String name = req.name().trim();
        if (subjects.existsByUserIdAndNameIgnoreCaseAndIdNot(user.getId(), name, id)) throw new IllegalArgumentException("A subject with this name already exists.");
        s.setName(name); s.setDescription(clean(req.description())); s.setColor(color(req.color()));
        return dto(subjects.save(s), user);
    }

    @Transactional
    public void delete(Long id, User user) {
        Subject s = find(id, user);
        if (tasks.countByUserIdAndSubjectId(user.getId(), id) + sessions.countByUserIdAndSubjectId(user.getId(), id) + goals.countByUserIdAndSubjectId(user.getId(), id) > 0)
            throw new IllegalStateException("This subject is in use. Reassign or remove its tasks, sessions, and goals first.");
        subjects.delete(s);
    }

    @Transactional(readOnly = true)
    public Subject find(Long id, User user) { return subjects.findByIdAndUserId(id, user.getId()).orElseThrow(() -> new NoSuchElementException("Subject not found.")); }

    private SubjectDTO dto(Subject s, User user) {
        return new SubjectDTO(s.getId(), s.getName(), s.getDescription(), s.getColor(),
                tasks.countByUserIdAndSubjectId(user.getId(), s.getId()),
                sessions.countByUserIdAndSubjectId(user.getId(), s.getId()),
                goals.countByUserIdAndSubjectId(user.getId(), s.getId()), s.getCreatedAt());
    }
    private String color(String value) { return value == null || value.isBlank() ? "#0284c7" : COLOR.matcher(value).matches() ? value : throwColor(); }
    private String throwColor() { throw new IllegalArgumentException("Color must be a six-digit hex value."); }
    private String clean(String value) { return value == null || value.isBlank() ? null : value.trim(); }
}
