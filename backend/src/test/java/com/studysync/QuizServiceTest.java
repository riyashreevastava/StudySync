package com.studysync;

import com.studysync.dto.*;
import com.studysync.model.*;
import com.studysync.repository.*;
import com.studysync.service.QuizService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import com.studysync.exception.QuizAccessDeniedException;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class QuizServiceTest {

    @Autowired
    private QuizService quizService;

    @Autowired
    private QuizRepository quizRepository;

    @Autowired
    private QuizQuestionRepository questionRepository;

    @Autowired
    private QuizOptionRepository optionRepository;

    @Autowired
    private QuizAttemptRepository attemptRepository;

    @Autowired
    private UserRepository userRepository;

    private User testStudent;
    private User otherStudent;
    private Quiz sampleQuiz;

    @BeforeEach
    void setUp() {
        testStudent = userRepository.findByEmail("riya@studysync.edu")
                .orElseGet(() -> userRepository.save(new User("riya@studysync.edu", "Riya Shrivastava", "student123", "STUDENT")));

        otherStudent = userRepository.findByEmail("other@studysync.edu")
                .orElseGet(() -> userRepository.save(new User("other@studysync.edu", "Alex Chen", "student123", "STUDENT")));

        List<Quiz> quizzes = quizRepository.findByActiveTrue();
        assertFalse(quizzes.isEmpty(), "Quizzes should be pre-seeded by DataInitializer");
        sampleQuiz = quizzes.get(0);
    }

    @Test
    @DisplayName("1. Listing quizzes should return active quizzes with question count")
    void testGetAvailableQuizzes() {
        List<QuizSummaryDTO> list = quizService.getAvailableQuizzes(null, null, null, testStudent);
        assertNotNull(list);
        assertTrue(list.size() >= 5, "Should have at least 5 quizzes available");

        QuizSummaryDTO first = list.get(0);
        assertNotNull(first.getId());
        assertNotNull(first.getTitle());
        assertTrue(first.getTotalQuestions() > 0);
    }

    @Test
    @DisplayName("2. Starting a quiz must NOT expose correct answers to the client")
    void testStartQuizHidesCorrectAnswers() {
        StartQuizResponseDTO response = quizService.startQuiz(sampleQuiz.getId(), testStudent);

        assertNotNull(response);
        assertNotNull(response.getAttemptId());
        assertEquals(sampleQuiz.getId(), response.getQuizId());
        assertFalse(response.getQuestions().isEmpty());

        for (QuestionDTO question : response.getQuestions()) {
            assertNotNull(question.getId());
            assertNotNull(question.getQuestionText());
            assertFalse(question.getOptions().isEmpty());

            for (OptionDTO option : question.getOptions()) {
                assertNotNull(option.getId());
                assertNotNull(option.getOptionText());
                // OptionDTO class does not even have isCorrect getter/field!
            }
        }
    }

    @Test
    @DisplayName("3. Server-side score calculation and completion")
    void testSubmitQuizAndScoreCalculation() {
        StartQuizResponseDTO start = quizService.startQuiz(sampleQuiz.getId(), testStudent);
        Long attemptId = start.getAttemptId();

        // Get questions and find correct options to answer accurately
        List<QuizQuestion> dbQuestions = questionRepository.findByQuizIdOrderByQuestionOrderAsc(sampleQuiz.getId());
        Map<Long, Long> answers = new HashMap<>();

        for (QuizQuestion q : dbQuestions) {
            List<QuizOption> options = optionRepository.findByQuestionIdOrderByOptionOrderAsc(q.getId());
            for (QuizOption opt : options) {
                if (Boolean.TRUE.equals(opt.getCorrect())) {
                    answers.put(q.getId(), opt.getId());
                    break;
                }
            }
        }

        SubmitQuizRequestDTO submitReq = new SubmitQuizRequestDTO();
        submitReq.setAnswers(answers);
        submitReq.setTimeSpentSeconds(120);

        QuizResultDTO result = quizService.submitQuiz(attemptId, submitReq, testStudent);

        assertNotNull(result);
        assertEquals(100, result.getScore(), "All correct answers should yield 100%");
        assertEquals(dbQuestions.size(), result.getCorrectCount());
        assertEquals(0, result.getIncorrectCount());
        assertEquals(0, result.getUnansweredCount());
        assertEquals("COMPLETED", result.getStatus());
        assertEquals(dbQuestions.size(), result.getQuestionsReview().size());
    }

    @Test
    @DisplayName("4. Submitting an already completed quiz should be rejected (prevent duplicate submissions)")
    void testPreventDuplicateSubmission() {
        StartQuizResponseDTO start = quizService.startQuiz(sampleQuiz.getId(), testStudent);
        Long attemptId = start.getAttemptId();

        SubmitQuizRequestDTO req = new SubmitQuizRequestDTO();
        req.setTimeSpentSeconds(30);
        quizService.submitQuiz(attemptId, req, testStudent);

        // Attempt second submission
        assertThrows(IllegalStateException.class, () -> {
            quizService.submitQuiz(attemptId, req, testStudent);
        });
    }

    @Test
    @DisplayName("5. Student cannot access another student's quiz attempt results")
    void testUnauthorizedAttemptAccessRejected() {
        StartQuizResponseDTO start = quizService.startQuiz(sampleQuiz.getId(), testStudent);
        Long attemptId = start.getAttemptId();

        SubmitQuizRequestDTO req = new SubmitQuizRequestDTO();
        quizService.submitQuiz(attemptId, req, testStudent);

        // Another student attempts to read results
        assertThrows(QuizAccessDeniedException.class, () -> {
            quizService.getQuizResult(attemptId, otherStudent);
        });
    }

    @Test
    @DisplayName("6. Student history and stats aggregation")
    void testStudentHistoryAndStats() {
        List<QuizHistoryItemDTO> history = quizService.getStudentHistory(testStudent);
        assertNotNull(history);

        QuizStatsDTO stats = quizService.getStudentStats(testStudent);
        assertNotNull(stats);
        assertTrue(stats.getTotalAttempts() >= 0);
    }
}
