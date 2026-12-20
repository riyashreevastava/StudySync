package com.studysync.service;

import com.studysync.dto.StudySessionDTO;
import com.studysync.model.*;
import com.studysync.repository.StudySessionRepository;
import com.studysync.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

@Service
public class StudySessionService {
    private final StudySessionRepository sessions;
    private final SubjectService subjects;
    private final UserRepository users;
    public StudySessionService(StudySessionRepository sessions, SubjectService subjects, UserRepository users) { this.sessions = sessions; this.subjects = subjects; this.users = users; }

    @Transactional(readOnly = true)
    public List<StudySessionDTO> list(User user) { return sessions.findByUserIdOrderByStartedAtDesc(user.getId()).stream().map(this::dto).collect(Collectors.toList()); }

    @Transactional
    public StudySessionDTO start(User user, Long subjectId) {
        user = users.findByIdForUpdate(user.getId()).orElseThrow(() -> new NoSuchElementException("User not found."));
        if (sessions.findFirstByUserIdAndStatusInOrderByStartedAtDesc(user.getId(), List.of("ACTIVE", "PAUSED")).isPresent())
            throw new IllegalStateException("Finish or resume your current study session first.");
        Subject subject = subjectId == null ? null : subjects.find(subjectId, user);
        return dto(sessions.save(new StudySession(user, subject)));
    }

    @Transactional
    public StudySessionDTO pause(Long id, User user) {
        StudySession s = find(id, user);
        if (!"ACTIVE".equals(s.getStatus())) throw new IllegalStateException("Only an active session can be paused.");
        s.setDurationSeconds(s.getDurationSeconds() + Duration.between(s.getActiveSince(), LocalDateTime.now()).getSeconds());
        s.setActiveSince(null); s.setStatus("PAUSED"); return dto(sessions.save(s));
    }

    @Transactional
    public StudySessionDTO resume(Long id, User user) {
        StudySession s = find(id, user);
        if (!"PAUSED".equals(s.getStatus())) throw new IllegalStateException("Only a paused session can be resumed.");
        s.setActiveSince(LocalDateTime.now()); s.setStatus("ACTIVE"); return dto(sessions.save(s));
    }

    @Transactional
    public StudySessionDTO stop(Long id, User user) {
        StudySession s = find(id, user);
        if ("COMPLETED".equals(s.getStatus())) return dto(s);
        if ("ACTIVE".equals(s.getStatus()) && s.getActiveSince() != null)
            s.setDurationSeconds(s.getDurationSeconds() + Duration.between(s.getActiveSince(), LocalDateTime.now()).getSeconds());
        s.setActiveSince(null); s.setEndedAt(LocalDateTime.now()); s.setStatus("COMPLETED");
        return dto(sessions.save(s));
    }

    @Transactional(readOnly = true)
    public StudySession find(Long id, User user) { return sessions.findByIdAndUserId(id, user.getId()).orElseThrow(() -> new NoSuchElementException("Study session not found.")); }

    public StudySessionDTO toDto(StudySession s) {
        long seconds = s.getDurationSeconds();
        if ("ACTIVE".equals(s.getStatus()) && s.getActiveSince() != null) seconds += Math.max(0, Duration.between(s.getActiveSince(), LocalDateTime.now()).getSeconds());
        return new StudySessionDTO(s.getId(), s.getStatus(), s.getStartedAt(), s.getEndedAt(), seconds,
                s.getSubject() == null ? null : s.getSubject().getId(), s.getSubject() == null ? null : s.getSubject().getName());
    }
    private StudySessionDTO dto(StudySession s) { return toDto(s); }
}
