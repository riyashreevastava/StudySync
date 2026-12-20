package com.studysync.repository;

import com.studysync.model.StudyTask;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface StudyTaskRepository extends JpaRepository<StudyTask, Long> {
    List<StudyTask> findByUserIdOrderByDueDateAscCreatedAtDesc(Long userId);
    Optional<StudyTask> findByIdAndUserId(Long id, Long userId);
    long countByUserIdAndSubjectId(Long userId, Long subjectId);
    long countByUserIdAndStatusIgnoreCase(Long userId, String status);
}
