package com.studysync.repository;

import com.studysync.model.AttemptStatus;
import com.studysync.model.QuizAttempt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import jakarta.persistence.LockModeType;

@Repository
public interface QuizAttemptRepository extends JpaRepository<QuizAttempt, Long> {

    List<QuizAttempt> findByStudentIdOrderByStartTimeDesc(Long studentId);

    List<QuizAttempt> findByStudentIdAndStatusOrderBySubmissionTimeDesc(Long studentId, AttemptStatus status);

    Optional<QuizAttempt> findByIdAndStudentId(Long id, Long studentId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT a FROM QuizAttempt a WHERE a.id = :id")
    Optional<QuizAttempt> findByIdForUpdate(@Param("id") Long id);

    @Query("SELECT MAX(a.score) FROM QuizAttempt a WHERE a.quiz.id = :quizId AND a.studentId = :studentId AND a.status = 'COMPLETED'")
    Integer findMaxScoreByQuizIdAndStudentId(@Param("quizId") Long quizId, @Param("studentId") Long studentId);

    @Query("SELECT a FROM QuizAttempt a WHERE a.studentId = :studentId AND a.quiz.id = :quizId AND a.status = 'IN_PROGRESS' ORDER BY a.startTime DESC")
    List<QuizAttempt> findActiveAttempts(@Param("studentId") Long studentId, @Param("quizId") Long quizId);
}
