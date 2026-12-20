package com.studysync.controller;

import com.studysync.dto.*;
import com.studysync.exception.QuizAccessDeniedException;
import com.studysync.model.User;
import com.studysync.service.AuthService;
import com.studysync.service.QuizService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/quizzes")
public class QuizController {

    private final QuizService quizService;
    private final AuthService authService;

    public QuizController(QuizService quizService, AuthService authService) {
        this.quizService = quizService;
        this.authService = authService;
    }

    private User resolveAuthenticatedUser(String authHeader, String emailHeader, String studentIdHeader) {
        // Quiz identity must come from the bearer credential. Identity headers are user-controlled.
        User user = authService.resolveUser(authHeader, null, null);
        if (user == null) {
            throw new SecurityException("Unauthorized: Authentication required.");
        }
        return user;
    }

    /**
     * 1. List available active quizzes with optional filters.
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<QuizSummaryDTO>>> getAvailableQuizzes(
            @RequestParam(required = false) String subject,
            @RequestParam(required = false) String difficulty,
            @RequestParam(required = false) String search,
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestHeader(value = "X-Student-Email", required = false) String emailHeader,
            @RequestHeader(value = "X-Student-Id", required = false) String studentIdHeader
    ) {
        User student = resolveAuthenticatedUser(authHeader, emailHeader, studentIdHeader);
        List<QuizSummaryDTO> quizzes = quizService.getAvailableQuizzes(subject, difficulty, search, student);
        return ResponseEntity.ok(ApiResponse.success("Available quizzes fetched successfully", quizzes));
    }

    /**
     * 1b. Fetch single quiz details by id.
     */
    @GetMapping("/{quizId}")
    public ResponseEntity<ApiResponse<QuizSummaryDTO>> getQuizById(
            @PathVariable Long quizId,
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestHeader(value = "X-Student-Email", required = false) String emailHeader,
            @RequestHeader(value = "X-Student-Id", required = false) String studentIdHeader
    ) {
        User student = resolveAuthenticatedUser(authHeader, emailHeader, studentIdHeader);
        QuizSummaryDTO quiz = quizService.getQuizById(quizId, student);
        return ResponseEntity.ok(ApiResponse.success("Quiz details fetched successfully", quiz));
    }

    /**
     * 2. Start a quiz attempt and return questions WITHOUT correct-answer flags.
     */
    @PostMapping("/{quizId}/start")
    public ResponseEntity<ApiResponse<StartQuizResponseDTO>> startQuiz(
            @PathVariable Long quizId,
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestHeader(value = "X-Student-Email", required = false) String emailHeader,
            @RequestHeader(value = "X-Student-Id", required = false) String studentIdHeader
    ) {
        User student = resolveAuthenticatedUser(authHeader, emailHeader, studentIdHeader);
        StartQuizResponseDTO response = quizService.startQuiz(quizId, student);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Quiz assessment started successfully", response));
    }

    /**
     * 3. Save or update live draft answer during assessment.
     */
    @PostMapping("/attempts/{attemptId}/save-answer")
    public ResponseEntity<ApiResponse<Void>> saveAnswer(
            @PathVariable Long attemptId,
            @Valid @RequestBody SaveAnswerRequestDTO req,
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestHeader(value = "X-Student-Email", required = false) String emailHeader,
            @RequestHeader(value = "X-Student-Id", required = false) String studentIdHeader
    ) {
        User student = resolveAuthenticatedUser(authHeader, emailHeader, studentIdHeader);
        quizService.saveAnswer(attemptId, req, student);
        return ResponseEntity.ok(ApiResponse.success("Answer saved successfully", null));
    }

    /**
     * 4. Submit assessment and calculate score on server.
     */
    @PostMapping("/attempts/{attemptId}/submit")
    public ResponseEntity<ApiResponse<QuizResultDTO>> submitQuiz(
            @PathVariable Long attemptId,
            @Valid @RequestBody SubmitQuizRequestDTO req,
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestHeader(value = "X-Student-Email", required = false) String emailHeader,
            @RequestHeader(value = "X-Student-Id", required = false) String studentIdHeader
    ) {
        User student = resolveAuthenticatedUser(authHeader, emailHeader, studentIdHeader);
        QuizResultDTO result = quizService.submitQuiz(attemptId, req, student);
        return ResponseEntity.ok(ApiResponse.success("Quiz assessment submitted and graded successfully", result));
    }

    /**
     * 5. Fetch completed results with question-by-question review & explanations.
     */
    @GetMapping("/attempts/{attemptId}/results")
    public ResponseEntity<ApiResponse<QuizResultDTO>> getQuizResult(
            @PathVariable Long attemptId,
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestHeader(value = "X-Student-Email", required = false) String emailHeader,
            @RequestHeader(value = "X-Student-Id", required = false) String studentIdHeader
    ) {
        User student = resolveAuthenticatedUser(authHeader, emailHeader, studentIdHeader);
        QuizResultDTO result = quizService.getQuizResult(attemptId, student);
        return ResponseEntity.ok(ApiResponse.success("Quiz results retrieved successfully", result));
    }

    /**
     * 6. Fetch historical quiz attempts for current student.
     */
    @GetMapping("/history")
    public ResponseEntity<ApiResponse<List<QuizHistoryItemDTO>>> getStudentHistory(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestHeader(value = "X-Student-Email", required = false) String emailHeader,
            @RequestHeader(value = "X-Student-Id", required = false) String studentIdHeader
    ) {
        User student = resolveAuthenticatedUser(authHeader, emailHeader, studentIdHeader);
        List<QuizHistoryItemDTO> history = quizService.getStudentHistory(student);
        return ResponseEntity.ok(ApiResponse.success("Quiz history retrieved successfully", history));
    }

    /**
     * 7. Fetch cumulative quiz performance stats for current student.
     */
    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<QuizStatsDTO>> getStudentStats(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestHeader(value = "X-Student-Email", required = false) String emailHeader,
            @RequestHeader(value = "X-Student-Id", required = false) String studentIdHeader
    ) {
        User student = resolveAuthenticatedUser(authHeader, emailHeader, studentIdHeader);
        QuizStatsDTO stats = quizService.getStudentStats(student);
        return ResponseEntity.ok(ApiResponse.success("Quiz statistics retrieved successfully", stats));
    }

    @ExceptionHandler(SecurityException.class)
    public ResponseEntity<ApiResponse<Void>> handleSecurityException(SecurityException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ApiResponse.error(ex.getMessage()));
    }

    @ExceptionHandler(QuizAccessDeniedException.class)
    public ResponseEntity<ApiResponse<Void>> handleAccessDenied(QuizAccessDeniedException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ApiResponse.error(ex.getMessage()));
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ApiResponse<Void>> handleIllegalStateException(IllegalStateException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ApiResponse.error(ex.getMessage()));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiResponse<Void>> handleIllegalArgumentException(IllegalArgumentException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ApiResponse.error(ex.getMessage()));
    }

    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<ApiResponse<Void>> handleNotFound(NoSuchElementException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiResponse.error(ex.getMessage()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleGenericException(Exception ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error("Server error: " + ex.getMessage()));
    }
}
