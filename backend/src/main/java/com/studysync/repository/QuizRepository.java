package com.studysync.repository;

import com.studysync.model.Quiz;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QuizRepository extends JpaRepository<Quiz, Long> {

    List<Quiz> findByActiveTrue();

    @Query("SELECT q FROM Quiz q WHERE q.active = true " +
           "AND (:subject IS NULL OR LOWER(q.subject) = LOWER(:subject) OR :subject = 'All') " +
           "AND (:difficulty IS NULL OR LOWER(q.difficulty) = LOWER(:difficulty) OR :difficulty = 'All') " +
           "AND (:search IS NULL OR LOWER(q.title) LIKE LOWER(CONCAT('%', :search, '%')) OR LOWER(q.description) LIKE LOWER(CONCAT('%', :search, '%')))")
    List<Quiz> searchQuizzes(
        @Param("subject") String subject,
        @Param("difficulty") String difficulty,
        @Param("search") String search
    );
}
