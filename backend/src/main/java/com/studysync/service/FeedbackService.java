package com.studysync.service;

import com.studysync.dto.FeedbackDTO;
import com.studysync.dto.FeedbackRequestDTO;
import com.studysync.dto.FeedbackStatusRequestDTO;
import com.studysync.model.Feedback;
import com.studysync.model.User;
import com.studysync.repository.FeedbackRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Set;

@Service
public class FeedbackService {
    private static final Set<String> CATEGORIES = Set.of("GENERAL", "BUG", "FEATURE");
    private static final Set<String> STATUSES = Set.of("OPEN", "IN_REVIEW", "RESOLVED", "CLOSED");
    private final FeedbackRepository feedback;
    public FeedbackService(FeedbackRepository feedback) { this.feedback = feedback; }
    @Transactional
    public FeedbackDTO submit(User user, FeedbackRequestDTO request) {
        String category = normalize(request.category());
        if (!CATEGORIES.contains(category)) throw new IllegalArgumentException("Choose General, Bug report, or Feature request.");
        Feedback created = feedback.save(new Feedback(user, category, request.subject().trim(), request.message().trim()));
        return dto(created);
    }
    @Transactional(readOnly = true)
    public List<FeedbackDTO> listMine(User user) { return feedback.findByUserIdOrderByCreatedAtDesc(user.getId()).stream().map(this::dto).toList(); }
    @Transactional(readOnly = true)
    public List<FeedbackDTO> listAll() { return feedback.findAllByOrderByCreatedAtDesc().stream().map(this::dto).toList(); }
    @Transactional
    public FeedbackDTO update(Long id, FeedbackStatusRequestDTO request) {
        Feedback item = feedback.findById(id).orElseThrow(() -> new NoSuchElementException("Feedback item not found."));
        String status = normalize(request.status());
        if (!STATUSES.contains(status)) throw new IllegalArgumentException("Invalid feedback status.");
        item.setStatus(status);
        item.setAdminResponse(request.adminResponse() == null || request.adminResponse().isBlank() ? null : request.adminResponse().trim());
        return dto(feedback.save(item));
    }
    private String normalize(String value) { return value == null ? "" : value.trim().toUpperCase(Locale.ROOT).replace(' ', '_'); }
    private FeedbackDTO dto(Feedback item) { return new FeedbackDTO(item.getId(), item.getCategory(), item.getSubject(), item.getMessage(), item.getStatus(), item.getAdminResponse(), item.getUser().getFullName(), item.getUser().getEmail(), item.getCreatedAt(), item.getUpdatedAt()); }
}
