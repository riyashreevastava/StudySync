package com.studysync.repository;

import com.studysync.model.StudyGoal;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface StudyGoalRepository extends JpaRepository<StudyGoal, Long> {
    List<StudyGoal> findByUserIdOrderByDueDateAscCreatedAtDesc(Long userId);
    Optional<StudyGoal> findByIdAndUserId(Long id, Long userId);
    long countByUserIdAndSubjectId(Long userId, Long subjectId);
    long countByUserIdAndCompletedFalse(Long userId);
}
