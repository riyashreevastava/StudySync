package com.studysync.service;

import com.studysync.dto.*;
import com.studysync.model.*;
import com.studysync.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.studysync.exception.QuizAccessDeniedException;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class QuizService {

    private final QuizRepository quizRepository;
    private final QuizQuestionRepository questionRepository;
    private final QuizOptionRepository optionRepository;
    private final QuizAttemptRepository attemptRepository;
    private final QuizAnswerRepository answerRepository;

    public QuizService(
            QuizRepository quizRepository,
            QuizQuestionRepository questionRepository,
            QuizOptionRepository optionRepository,
            QuizAttemptRepository attemptRepository,
            QuizAnswerRepository answerRepository
    ) {
        this.quizRepository = quizRepository;
        this.questionRepository = questionRepository;
        this.optionRepository = optionRepository;
        this.attemptRepository = attemptRepository;
        this.answerRepository = answerRepository;
    }

    /**
     * 1. List available quizzes with optional filters and student's personal best score.
     */
    @Transactional(readOnly = true)
    public List<QuizSummaryDTO> getAvailableQuizzes(String subject, String difficulty, String search, User student) {
        List<Quiz> quizzes;
        if ((subject != null && !subject.isBlank() && !subject.equalsIgnoreCase("All")) ||
            (difficulty != null && !difficulty.isBlank() && !difficulty.equalsIgnoreCase("All")) ||
            (search != null && !search.isBlank())) {
            quizzes = quizRepository.searchQuizzes(
                (subject != null && !subject.isBlank()) ? subject : null,
                (difficulty != null && !difficulty.isBlank()) ? difficulty : null,
                (search != null && !search.isBlank()) ? search.trim() : null
            );
        } else {
            quizzes = quizRepository.findByActiveTrue();
        }

        return quizzes.stream().map(q -> {
            QuizSummaryDTO dto = new QuizSummaryDTO(
                q.getId(),
                q.getTitle(),
                q.getDescription(),
                q.getSubject(),
                q.getDifficulty(),
                q.getDurationMinutes(),
                q.getQuestions().size(),
                q.getActive()
            );

            if (student != null) {
                Integer best = attemptRepository.findMaxScoreByQuizIdAndStudentId(q.getId(), student.getId());
                dto.setBestScore(best);
            }

            return dto;
        }).collect(Collectors.toList());
    }

    /**
     * Get single quiz summary by ID
     */
    @Transactional(readOnly = true)
    public QuizSummaryDTO getQuizById(Long quizId, User student) {
        Quiz q = quizRepository.findById(quizId)
                .orElseThrow(() -> new NoSuchElementException("Quiz not found with id: " + quizId));
        if (!Boolean.TRUE.equals(q.getActive())) throw new NoSuchElementException("Quiz not found with id: " + quizId);

        QuizSummaryDTO dto = new QuizSummaryDTO(
                q.getId(),
                q.getTitle(),
                q.getDescription(),
                q.getSubject(),
                q.getDifficulty(),
                q.getDurationMinutes(),
                q.getQuestions().size(),
                q.getActive()
        );

        if (student != null) {
            Integer best = attemptRepository.findMaxScoreByQuizIdAndStudentId(q.getId(), student.getId());
            dto.setBestScore(best);
        }

        return dto;
    }

    /**
     * 2. Start a quiz attempt for an authenticated student.
     * Secure: Exposes questions and options, but NEVER the correct-answer indicator or explanation!
     */
    @Transactional
    public StartQuizResponseDTO startQuiz(Long quizId, User student) {
        if (student == null) {
            throw new SecurityException("Authentication required to take quizzes.");
        }

        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new NoSuchElementException("Quiz not found with id: " + quizId));

        if (!Boolean.TRUE.equals(quiz.getActive())) {
            throw new IllegalStateException("This quiz is currently inactive.");
        }

        List<QuizQuestion> questions = questionRepository.findByQuizIdOrderByQuestionOrderAsc(quizId);
        if (questions.isEmpty()) {
            throw new IllegalStateException("Quiz contains no questions.");
        }

        // Create new Attempt
        QuizAttempt attempt = new QuizAttempt(
                student.getId(),
                student.getEmail(),
                student.getFullName(),
                quiz,
                questions.size()
        );
        attempt = attemptRepository.save(attempt);

        // Build response DTO WITHOUT sensitive answer data
        StartQuizResponseDTO response = new StartQuizResponseDTO();
        response.setAttemptId(attempt.getId());
        response.setQuizId(quiz.getId());
        response.setQuizTitle(quiz.getTitle());
        response.setSubject(quiz.getSubject());
        response.setDifficulty(quiz.getDifficulty());
        response.setDurationMinutes(quiz.getDurationMinutes());
        response.setTotalQuestions(questions.size());
        response.setStartTime(attempt.getStartTime());

        List<QuestionDTO> questionDTOs = questions.stream().map(q -> {
            List<QuizOption> options = optionRepository.findByQuestionIdOrderByOptionOrderAsc(q.getId());
            List<OptionDTO> optionDTOs = options.stream()
                    .map(o -> new OptionDTO(o.getId(), o.getOptionText(), o.getOptionOrder()))
                    .collect(Collectors.toList());

            return new QuestionDTO(q.getId(), q.getQuestionText(), q.getQuestionOrder(), optionDTOs);
        }).collect(Collectors.toList());

        response.setQuestions(questionDTOs);
        return response;
    }

    /**
     * 3. Save or update single answer draft during quiz.
     */
    @Transactional
    public void saveAnswer(Long attemptId, SaveAnswerRequestDTO req, User student) {
        if (student == null) {
            throw new SecurityException("Authentication required.");
        }

        QuizAttempt attempt = attemptRepository.findByIdForUpdate(attemptId)
                .orElseThrow(() -> new NoSuchElementException("Quiz attempt not found with id: " + attemptId));

        validateAttemptOwnership(attempt, student);

        if (attempt.getStatus() != AttemptStatus.IN_PROGRESS) {
            throw new IllegalStateException("Cannot update answers for an attempt that is " + attempt.getStatus());
        }

        QuizQuestion question = questionRepository.findById(req.getQuestionId())
                .orElseThrow(() -> new NoSuchElementException("Question not found with id: " + req.getQuestionId()));
        if (!question.getQuiz().getId().equals(attempt.getQuiz().getId())) throw new IllegalArgumentException("Question does not belong to this quiz attempt.");

        QuizOption selectedOption = null;
        if (req.getSelectedOptionId() != null) {
            selectedOption = optionRepository.findById(req.getSelectedOptionId())
                    .orElseThrow(() -> new NoSuchElementException("Option not found with id: " + req.getSelectedOptionId()));

            // Validate option belongs to question
            if (!selectedOption.getQuestion().getId().equals(question.getId())) {
                throw new IllegalArgumentException("Selected option does not belong to the given question.");
            }
        }

        Optional<QuizAnswer> existingAnswerOpt = answerRepository.findByAttemptIdAndQuestionId(attemptId, question.getId());
        QuizAnswer answer = existingAnswerOpt.orElseGet(() -> new QuizAnswer(attempt, question, null, false, false));

        answer.setSelectedOption(selectedOption);
        answer.setCorrect(selectedOption != null && Boolean.TRUE.equals(selectedOption.getCorrect()));
        answer.setMarkedForReview(Boolean.TRUE.equals(req.getMarkedForReview()));

        answerRepository.save(answer);
    }

    /**
     * 4. Submit quiz attempt and calculate score on the server!
     * Ensures transactionality and prevents duplicate submissions.
     */
    @Transactional
    public QuizResultDTO submitQuiz(Long attemptId, SubmitQuizRequestDTO req, User student) {
        if (student == null) {
            throw new SecurityException("Authentication required.");
        }

        QuizAttempt attempt = attemptRepository.findByIdForUpdate(attemptId)
                .orElseThrow(() -> new NoSuchElementException("Quiz attempt not found with id: " + attemptId));

        validateAttemptOwnership(attempt, student);

        // Prevent unauthorized or duplicate submissions
        if (attempt.getStatus() != AttemptStatus.IN_PROGRESS) {
            throw new IllegalStateException("Quiz attempt has already been submitted or finalized.");
        }

        Quiz quiz = attempt.getQuiz();
        final QuizAttempt currentAttempt = attempt;
        List<QuizQuestion> questions = questionRepository.findByQuizIdOrderByQuestionOrderAsc(quiz.getId());

        int correctCount = 0;
        int incorrectCount = 0;
        int unansweredCount = 0;

        Set<Long> markedSet = new HashSet<>(req.getMarkedForReview() != null ? req.getMarkedForReview() : Collections.emptyList());

        for (QuizQuestion question : questions) {
            Long selectedOptionId = req.getAnswers() != null ? req.getAnswers().get(question.getId()) : null;

            QuizOption selectedOption = null;
            boolean isCorrect = false;

            if (selectedOptionId != null) {
                    selectedOption = optionRepository.findById(selectedOptionId)
                            .orElseThrow(() -> new IllegalArgumentException("Selected answer option does not exist."));

                // Verify option validity
                if (selectedOption != null && selectedOption.getQuestion().getId().equals(question.getId())) {
                    if (Boolean.TRUE.equals(selectedOption.getCorrect())) {
                        correctCount++;
                        isCorrect = true;
                    } else {
                        incorrectCount++;
                    }
                } else {
                    throw new IllegalArgumentException("Selected answer option does not belong to this question.");
                }
            } else {
                unansweredCount++;
            }

            // Save or update QuizAnswer record
            Optional<QuizAnswer> existingOpt = answerRepository.findByAttemptIdAndQuestionId(attemptId, question.getId());
            QuizAnswer answer = existingOpt.orElseGet(() -> new QuizAnswer(currentAttempt, question, null, false, false));

            answer.setSelectedOption(selectedOption);
            answer.setCorrect(isCorrect);
            answer.setMarkedForReview(markedSet.contains(question.getId()));
            answerRepository.save(answer);
        }

        int totalQuestions = questions.size();
        int scorePercentage = totalQuestions > 0 ? Math.round((correctCount * 100.0f) / totalQuestions) : 0;

        attempt.setSubmissionTime(LocalDateTime.now());
        attempt.setScore(scorePercentage);
        attempt.setTotalQuestions(totalQuestions);
        attempt.setCorrectCount(correctCount);
        attempt.setIncorrectCount(incorrectCount);
        attempt.setUnansweredCount(unansweredCount);
        int reportedSeconds = req.getTimeSpentSeconds() == null ? 0 : req.getTimeSpentSeconds();
        if (reportedSeconds < 0) throw new IllegalArgumentException("Time spent cannot be negative.");
        int maxSeconds = Math.max(0, attempt.getQuiz().getDurationMinutes() * 60);
        int elapsedSeconds = (int) Math.max(0, java.time.Duration.between(attempt.getStartTime(), LocalDateTime.now()).getSeconds());
        attempt.setTimeSpentSeconds(Math.min(Math.min(reportedSeconds, elapsedSeconds), maxSeconds));
        attempt.setStatus(AttemptStatus.COMPLETED);

        attempt = attemptRepository.save(attempt);

        return buildQuizResultDTO(attempt, questions);
    }

    /**
     * 5. Fetch completed quiz results with question-by-question review and explanations.
     * Strict check: Students can only access their own results!
     */
    @Transactional(readOnly = true)
    public QuizResultDTO getQuizResult(Long attemptId, User student) {
        if (student == null) {
            throw new SecurityException("Authentication required.");
        }

        QuizAttempt attempt = attemptRepository.findById(attemptId)
                .orElseThrow(() -> new NoSuchElementException("Quiz attempt not found with id: " + attemptId));

        validateAttemptOwnership(attempt, student);

        if (attempt.getStatus() != AttemptStatus.COMPLETED) {
            throw new IllegalStateException("Assessment is still in progress. Please submit first.");
        }

        List<QuizQuestion> questions = questionRepository.findByQuizIdOrderByQuestionOrderAsc(attempt.getQuiz().getId());
        return buildQuizResultDTO(attempt, questions);
    }

    /**
     * 6. Fetch historical quiz attempts for the authenticated student.
     */
    @Transactional(readOnly = true)
    public List<QuizHistoryItemDTO> getStudentHistory(User student) {
        if (student == null) {
            throw new SecurityException("Authentication required.");
        }

        List<QuizAttempt> attempts = attemptRepository.findByStudentIdAndStatusOrderBySubmissionTimeDesc(
                student.getId(),
                AttemptStatus.COMPLETED
        );

        return attempts.stream().map(a -> {
            QuizHistoryItemDTO dto = new QuizHistoryItemDTO();
            dto.setAttemptId(a.getId());
            dto.setQuizId(a.getQuiz().getId());
            dto.setQuizTitle(a.getQuiz().getTitle());
            dto.setSubject(a.getQuiz().getSubject());
            dto.setDifficulty(a.getQuiz().getDifficulty());
            dto.setScore(a.getScore());
            dto.setTotalQuestions(a.getTotalQuestions());
            dto.setCorrectCount(a.getCorrectCount());
            dto.setTimeSpentSeconds(a.getTimeSpentSeconds());
            dto.setCompletedAt(a.getSubmissionTime());
            dto.setStatus(a.getStatus().name());
            return dto;
        }).collect(Collectors.toList());
    }

    /**
     * 7. Fetch cumulative summary statistics for student.
     */
    @Transactional(readOnly = true)
    public QuizStatsDTO getStudentStats(User student) {
        if (student == null) {
            return new QuizStatsDTO(0, 0, "None", 0, 0);
        }

        List<QuizAttempt> attempts = attemptRepository.findByStudentIdAndStatusOrderBySubmissionTimeDesc(
                student.getId(),
                AttemptStatus.COMPLETED
        );

        if (attempts.isEmpty()) {
            return new QuizStatsDTO(0, 0, "None", 0, 0);
        }

        int totalAttempts = attempts.size();
        int totalScore = attempts.stream().mapToInt(a -> a.getScore() != null ? a.getScore() : 0).sum();
        int averageScore = Math.round((float) totalScore / totalAttempts);
        int totalSeconds = attempts.stream().mapToInt(a -> a.getTimeSpentSeconds() != null ? a.getTimeSpentSeconds() : 0).sum();
        int totalTimeMinutes = Math.round((float) totalSeconds / 60);
        int passedCount = (int) attempts.stream().filter(a -> a.getScore() != null && a.getScore() >= 60).count();

        // Best subject computation
        Map<String, List<Integer>> subjectScores = new HashMap<>();
        attempts.forEach(a -> {
            subjectScores.computeIfAbsent(a.getQuiz().getSubject(), k -> new ArrayList<>())
                    .add(a.getScore() != null ? a.getScore() : 0);
        });

        String bestSubject = "Data Structures";
        float bestAvg = -1f;
        for (Map.Entry<String, List<Integer>> entry : subjectScores.entrySet()) {
            float avg = (float) entry.getValue().stream().mapToInt(Integer::intValue).average().orElse(0.0);
            if (avg > bestAvg) {
                bestAvg = avg;
                bestSubject = entry.getKey();
            }
        }

        return new QuizStatsDTO(totalAttempts, averageScore, bestSubject, totalTimeMinutes, passedCount);
    }

    private void validateAttemptOwnership(QuizAttempt attempt, User student) {
        if (!"ADMIN".equalsIgnoreCase(student.getRole()) && !attempt.getStudentId().equals(student.getId())) {
            throw new QuizAccessDeniedException("You can only access your own quiz attempts.");
        }
    }

    private QuizResultDTO buildQuizResultDTO(QuizAttempt attempt, List<QuizQuestion> questions) {
        List<QuizAnswer> answers = answerRepository.findByAttemptId(attempt.getId());
        Map<Long, QuizAnswer> answerMap = answers.stream()
                .collect(Collectors.toMap(a -> a.getQuestion().getId(), a -> a, (k1, k2) -> k1));

        QuizResultDTO dto = new QuizResultDTO();
        dto.setAttemptId(attempt.getId());
        dto.setQuizId(attempt.getQuiz().getId());
        dto.setQuizTitle(attempt.getQuiz().getTitle());
        dto.setSubject(attempt.getQuiz().getSubject());
        dto.setDifficulty(attempt.getQuiz().getDifficulty());
        dto.setScore(attempt.getScore());
        dto.setTotalQuestions(attempt.getTotalQuestions());
        dto.setCorrectCount(attempt.getCorrectCount());
        dto.setIncorrectCount(attempt.getIncorrectCount());
        dto.setUnansweredCount(attempt.getUnansweredCount());
        dto.setTimeSpentSeconds(attempt.getTimeSpentSeconds());
        dto.setCompletedAt(attempt.getSubmissionTime());
        dto.setStatus(attempt.getStatus().name());

        List<QuestionReviewDTO> reviews = questions.stream().map(q -> {
            QuizAnswer answer = answerMap.get(q.getId());
            List<QuizOption> options = optionRepository.findByQuestionIdOrderByOptionOrderAsc(q.getId());

            QuestionReviewDTO qReview = new QuestionReviewDTO();
            qReview.setQuestionId(q.getId());
            qReview.setQuestionText(q.getQuestionText());
            qReview.setQuestionOrder(q.getQuestionOrder());
            qReview.setExplanation(q.getExplanation());
            qReview.setIsMarkedForReview(answer != null && Boolean.TRUE.equals(answer.getMarkedForReview()));

            Long selectedOptId = (answer != null && answer.getSelectedOption() != null)
                    ? answer.getSelectedOption().getId()
                    : null;
            qReview.setSelectedOptionId(selectedOptId);

            Long correctOptId = options.stream()
                    .filter(o -> Boolean.TRUE.equals(o.getCorrect()))
                    .map(QuizOption::getId)
                    .findFirst()
                    .orElse(null);
            qReview.setCorrectOptionId(correctOptId);

            qReview.setIsCorrect(answer != null && Boolean.TRUE.equals(answer.getCorrect()));

            List<QuestionReviewDTO.OptionReviewDTO> optReviews = options.stream()
                    .map(o -> new QuestionReviewDTO.OptionReviewDTO(
                            o.getId(),
                            o.getOptionText(),
                            o.getOptionOrder(),
                            Boolean.TRUE.equals(o.getCorrect())
                    )).collect(Collectors.toList());

            qReview.setOptions(optReviews);
            return qReview;
        }).collect(Collectors.toList());

        dto.setQuestionsReview(reviews);
        return dto;
    }
}
