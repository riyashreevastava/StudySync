import React, { useState, useEffect, useCallback, useRef } from 'react';
import { useParams, useNavigate, Link } from 'react-router-dom';
import {
  Timer,
  ChevronLeft,
  ChevronRight,
  Bookmark,
  Flag,
  AlertTriangle,
  CheckCircle2,
  HelpCircle,
  ArrowLeft,
  Send,
  XCircle
} from 'lucide-react';
import { Card, CardHeader, CardTitle, CardContent } from '../../components/ui/Card';
import Button from '../../components/ui/Button';
import Badge from '../../components/ui/Badge';
import Modal from '../../components/ui/Modal';
import ProgressBar from '../../components/ui/ProgressBar';
import LoadingSpinner from '../../components/ui/LoadingSpinner';
import { useToast } from '../../context/ToastContext';
import { startQuiz, submitQuiz, saveDraftAnswer } from '../../services/quizService';

export const TakeQuizPage = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const toast = useToast();

  const [quiz, setQuiz] = useState(null);
  const [attemptId, setAttemptId] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  const [currentIndex, setCurrentIndex] = useState(0);
  const [answers, setAnswers] = useState({}); // { [questionId]: optionId }
  const [markedForReview, setMarkedForReview] = useState(new Set());
  const [isSubmitModalOpen, setIsSubmitModalOpen] = useState(false);
  const [isSubmitting, setIsSubmitting] = useState(false);

  // Timer in seconds
  const [timeLeft, setTimeLeft] = useState(600);
  const [timeSpent, setTimeSpent] = useState(0);
  const submitGuard = useRef(false);

  // Initialize Quiz Assessment from backend
  useEffect(() => {
    let isMounted = true;
    const initAssessment = async () => {
      try {
        setLoading(true);
        setError(null);
        const data = await startQuiz(id);
        if (isMounted) {
          setQuiz(data);
          setAttemptId(data.attemptId);
          setTimeLeft((data.durationMinutes || 10) * 60);
        }
      } catch (err) {
        if (isMounted) setError(err.message || 'Failed to initialize assessment');
      } finally {
        if (isMounted) setLoading(false);
      }
    };

    initAssessment();
    return () => {
      isMounted = false;
    };
  }, [id]);

  // Submit quiz function
  const handleSubmitQuiz = useCallback(async () => {
    if (!quiz || isSubmitting || submitGuard.current) return;
    submitGuard.current = true;
    setIsSubmitting(true);

    try {
      const result = await submitQuiz({
        attemptId,
        answers,
        timeSpentSeconds: timeSpent,
        markedForReview: Array.from(markedForReview),
        quizId: quiz.quizId || quiz.id,
      });

      toast.success(`Quiz completed! You scored ${result.score}%.`, 'Assessment Submitted');
      navigate(`/quiz/results/${result.attemptId}`);
    } catch (err) {
      submitGuard.current = false;
      toast.error(err.message || 'Failed to submit quiz. Please try again.');
      setIsSubmitting(false);
      setIsSubmitModalOpen(false);
    }
  }, [quiz, attemptId, answers, timeSpent, markedForReview, isSubmitting, toast, navigate]);

  // Countdown timer effect
  useEffect(() => {
    if (!quiz) return;

    const timer = setInterval(() => {
      setTimeLeft((prev) => {
        if (prev <= 1) {
          clearInterval(timer);
          toast.warning('Time has expired! Submitting your quiz now...', 'Time Up');
          handleSubmitQuiz();
          return 0;
        }
        return prev - 1;
      });
      setTimeSpent((prev) => prev + 1);
    }, 1000);

    return () => clearInterval(timer);
  }, [quiz, handleSubmitQuiz, toast]);

  if (loading) {
    return (
      <div className="py-24 flex flex-col items-center justify-center animate-fade-in">
        <LoadingSpinner size="xl" message="Initializing assessment and loading questions..." />
      </div>
    );
  }

  if (!quiz || !quiz.questions || quiz.questions.length === 0) {
    return (
      <div className="max-w-xl mx-auto py-12 text-center">
        <div className="w-16 h-16 rounded-3xl bg-rose-50 text-rose-500 mx-auto flex items-center justify-center mb-4 border border-rose-100">
          <AlertTriangle className="w-8 h-8" />
        </div>
        <h2 className="text-xl font-bold text-navy-900">{error ? 'Could Not Start Quiz' : 'Quiz Not Found'}</h2>
        <p className="text-xs text-navy-500 mt-1 mb-6">
          {error || 'The requested quiz ID does not exist or has no questions available.'}
        </p>
        <Link to="/quiz">
          <Button variant="outline" icon={ArrowLeft}>
            Back to Quiz Center
          </Button>
        </Link>
      </div>
    );
  }

  const currentQuestion = quiz.questions[currentIndex] || quiz.questions[0];
  const totalQuestions = quiz.questions.length;
  const answeredCount = Object.keys(answers).length;
  const unansweredCount = totalQuestions - answeredCount;
  const isCurrentMarked = markedForReview.has(currentQuestion?.id);

  // Format time MM:SS
  const minutes = Math.floor(timeLeft / 60);
  const seconds = timeLeft % 60;
  const formattedTime = `${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}`;
  const isTimeCritical = timeLeft < 120; // less than 2 minutes

  const handleSelectOption = (optionId) => {
    setAnswers((prev) => ({
      ...prev,
      [currentQuestion.id]: optionId,
    }));

    if (attemptId) {
      saveDraftAnswer({
        attemptId,
        questionId: currentQuestion.id,
        selectedOptionId: optionId,
        markedForReview: markedForReview.has(currentQuestion.id),
      }).catch((err) => toast.error(err.message || 'Could not save this answer yet. It will be included when you submit.'));
    }
  };

  const handleClearOption = () => {
    setAnswers((prev) => {
      const next = { ...prev };
      delete next[currentQuestion.id];
      return next;
    });
    if (attemptId) saveDraftAnswer({ attemptId, questionId: currentQuestion.id, selectedOptionId: null, markedForReview: markedForReview.has(currentQuestion.id) })
      .catch((err) => toast.error(err.message || 'Could not sync the cleared answer.'));
  };

  const toggleMarkForReview = () => {
    setMarkedForReview((prev) => {
      const next = new Set(prev);
      if (next.has(currentQuestion.id)) {
        next.delete(currentQuestion.id);
      } else {
        next.add(currentQuestion.id);
      }
      return next;
    });
  };

  const optionLetters = ['A', 'B', 'C', 'D'];

  return (
    <div className="space-y-6 max-w-6xl mx-auto animate-fade-in">
      {/* Top Header Bar */}
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4 p-4 md:p-5 bg-white rounded-2xl border border-navy-100/80 shadow-soft">
        <div className="flex items-center gap-3">
          <Link to="/quiz" className="p-2 text-navy-400 hover:text-navy-700 hover:bg-navy-50 rounded-xl transition-colors">
            <ArrowLeft className="w-5 h-5" />
          </Link>
          <div>
            <div className="flex items-center gap-2">
              <h1 className="text-base md:text-lg font-bold text-navy-900 truncate">
                {quiz.title}
              </h1>
              <Badge variant="primary" size="sm">
                {quiz.subject}
              </Badge>
            </div>
            <p className="text-xs text-navy-400 mt-0.5">
              Question {currentIndex + 1} of {totalQuestions} • {answeredCount} Answered
            </p>
          </div>
        </div>

        {/* Timer Pill */}
        <div className="flex items-center gap-3 self-end sm:self-auto">
          <div
            className={`flex items-center gap-2 px-3.5 py-1.5 rounded-xl border font-bold text-sm transition-colors ${
              isTimeCritical
                ? 'bg-rose-50 text-rose-600 border-rose-200 animate-pulse'
                : 'bg-navy-50/70 text-navy-700 border-navy-200'
            }`}
          >
            <Timer className={`w-4 h-4 ${isTimeCritical ? 'text-rose-500' : 'text-primary-600'}`} />
            <span>{formattedTime}</span>
          </div>

          <Button
            variant="primary"
            size="sm"
            onClick={() => setIsSubmitModalOpen(true)}
            icon={Send}
            className="shadow-sm"
          >
            Submit Quiz
          </Button>
        </div>
      </div>

      {/* Progress Bar */}
      <ProgressBar
        value={currentIndex + 1}
        max={totalQuestions}
        size="sm"
        color="primary"
      />

      {/* Main Content Layout: Question Card (8 cols) + Side Navigator (4 cols) */}
      <div className="grid grid-cols-1 lg:grid-cols-12 gap-6 items-start">
        {/* Left Column: Active Question Card */}
        <div className="lg:col-span-8 space-y-4">
          <Card className="p-6 md:p-8 border border-navy-100/80 shadow-card">
            {/* Question Header & Review Flag */}
            <div className="flex items-center justify-between gap-3 pb-4 border-b border-navy-100/80">
              <div className="flex items-center gap-2">
                <span className="px-2.5 py-1 rounded-lg bg-primary-50 text-primary-700 font-bold text-xs">
                  Q{currentIndex + 1}
                </span>
                <span className="text-xs font-semibold text-navy-400">Multiple Choice</span>
              </div>

              <button
                type="button"
                onClick={toggleMarkForReview}
                className={`inline-flex items-center gap-1.5 px-3 py-1.5 rounded-xl text-xs font-semibold transition-all ${
                  isCurrentMarked
                    ? 'bg-amber-100 text-amber-800 border border-amber-300'
                    : 'bg-navy-50 text-navy-600 hover:bg-navy-100 border border-transparent'
                }`}
              >
                <Bookmark className={`w-3.5 h-3.5 ${isCurrentMarked ? 'fill-amber-600 text-amber-600' : ''}`} />
                <span>{isCurrentMarked ? 'Marked for Review' : 'Mark for Review'}</span>
              </button>
            </div>

            {/* Question Text */}
            <div className="my-6">
              <h2 className="text-base md:text-lg font-bold text-navy-900 leading-relaxed">
                {currentQuestion.questionText}
              </h2>
            </div>

            {/* Options List */}
            <div className="space-y-3">
              {currentQuestion.options.map((option, optIdx) => {
                const optionId = typeof option === 'object' ? option.id : optIdx;
                const optionText = typeof option === 'object' ? option.optionText : option;
                const isSelected = answers[currentQuestion.id] === optionId;

                return (
                  <div
                    key={optionId || optIdx}
                    onClick={() => handleSelectOption(optionId)}
                    className={`flex items-start gap-3.5 p-4 rounded-2xl border transition-all duration-150 cursor-pointer select-none ${
                      isSelected
                        ? 'bg-primary-50/70 border-primary-500 shadow-sm ring-1 ring-primary-500'
                        : 'bg-white border-navy-200/80 hover:border-navy-300 hover:bg-navy-50/40'
                    }`}
                  >
                    {/* Option letter pill */}
                    <div
                      className={`w-7 h-7 rounded-xl flex items-center justify-center font-bold text-xs shrink-0 transition-colors ${
                        isSelected
                          ? 'bg-primary-600 text-white'
                          : 'bg-navy-100 text-navy-600'
                      }`}
                    >
                      {optionLetters[optIdx]}
                    </div>

                    <div className="flex-1 text-xs md:text-sm text-navy-800 pt-0.5 leading-relaxed font-medium">
                      {optionText}
                    </div>

                    {/* Radio indicator */}
                    <div
                      className={`w-5 h-5 rounded-full border flex items-center justify-center shrink-0 mt-0.5 ${
                        isSelected
                          ? 'border-primary-600 bg-primary-600 text-white'
                          : 'border-navy-300 bg-white'
                      }`}
                    >
                      {isSelected && <div className="w-2 h-2 rounded-full bg-white" />}
                    </div>
                  </div>
                );
              })}
            </div>

            {/* Card Footer Navigation Buttons */}
            <div className="flex items-center justify-between gap-3 mt-8 pt-6 border-t border-navy-100/80">
              <Button
                variant="outline"
                size="sm"
                onClick={() => setCurrentIndex((prev) => Math.max(prev - 1, 0))}
                disabled={currentIndex === 0}
                icon={ChevronLeft}
              >
                Previous
              </Button>

              <div className="flex items-center gap-2">
                {answers[currentQuestion.id] !== undefined && (
                  <Button
                    variant="ghost"
                    size="sm"
                    onClick={handleClearOption}
                    className="text-xs text-navy-500 hover:text-navy-800"
                  >
                    Clear Choice
                  </Button>
                )}

                {currentIndex < totalQuestions - 1 ? (
                  <Button
                    variant="primary"
                    size="sm"
                    onClick={() => setCurrentIndex((prev) => Math.min(prev + 1, totalQuestions - 1))}
                    icon={ChevronRight}
                    iconPosition="right"
                  >
                    Next Question
                  </Button>
                ) : (
                  <Button
                    variant="primary"
                    size="sm"
                    onClick={() => setIsSubmitModalOpen(true)}
                    icon={Send}
                    iconPosition="right"
                  >
                    Review & Submit
                  </Button>
                )}
              </div>
            </div>
          </Card>
        </div>

        {/* Right Column: Question Navigator */}
        <div className="lg:col-span-4 space-y-4">
          <Card className="p-5 border border-navy-100/80 shadow-soft">
            <CardTitle className="text-sm font-bold text-navy-900 mb-3">
              Question Navigator
            </CardTitle>

            {/* Questions Grid */}
            <div className="grid grid-cols-5 gap-2.5 my-4">
              {quiz.questions.map((q, idx) => {
                const isCurrent = idx === currentIndex;
                const isAnswered = answers[q.id] !== undefined;
                const isMarked = markedForReview.has(q.id);

                let badgeStyles = 'bg-navy-50 text-navy-600 border-navy-200 hover:bg-navy-100';
                if (isCurrent) {
                  badgeStyles = 'bg-primary-600 text-white border-primary-600 ring-2 ring-primary-300';
                } else if (isMarked) {
                  badgeStyles = 'bg-amber-100 text-amber-900 border-amber-300 font-bold';
                } else if (isAnswered) {
                  badgeStyles = 'bg-emerald-50 text-emerald-700 border-emerald-300 font-bold';
                }

                return (
                  <button
                    key={q.id}
                    type="button"
                    onClick={() => setCurrentIndex(idx)}
                    className={`h-10 rounded-xl border flex flex-col items-center justify-center text-xs font-semibold transition-all relative ${badgeStyles}`}
                  >
                    <span>{idx + 1}</span>
                    {isMarked && (
                      <span className="w-1.5 h-1.5 rounded-full bg-amber-500 absolute top-1 right-1" />
                    )}
                  </button>
                );
              })}
            </div>

            {/* Navigator Legend */}
            <div className="pt-4 border-t border-navy-100/80 space-y-2 text-xs">
              <div className="flex items-center justify-between text-navy-600">
                <span className="flex items-center gap-2">
                  <span className="w-3 h-3 rounded-full bg-emerald-500 shrink-0" />
                  Answered
                </span>
                <span className="font-bold text-navy-900">{answeredCount}</span>
              </div>

              <div className="flex items-center justify-between text-navy-600">
                <span className="flex items-center gap-2">
                  <span className="w-3 h-3 rounded-full bg-amber-400 shrink-0" />
                  Marked for Review
                </span>
                <span className="font-bold text-navy-900">{markedForReview.size}</span>
              </div>

              <div className="flex items-center justify-between text-navy-600">
                <span className="flex items-center gap-2">
                  <span className="w-3 h-3 rounded-full bg-navy-200 shrink-0" />
                  Unanswered
                </span>
                <span className="font-bold text-navy-900">{unansweredCount}</span>
              </div>
            </div>

            {/* Quick Submit Action */}
            <div className="pt-4 mt-2">
              <Button
                variant="primary"
                size="md"
                className="w-full text-xs font-semibold shadow-sm"
                onClick={() => setIsSubmitModalOpen(true)}
                icon={Send}
              >
                Submit Assessment
              </Button>
            </div>
          </Card>
        </div>
      </div>

      {/* Submit Confirmation Modal */}
      <Modal
        isOpen={isSubmitModalOpen}
        onClose={() => !isSubmitting && setIsSubmitModalOpen(false)}
        title="Submit Quiz Assessment"
        maxWidth="max-w-md"
      >
        <div className="space-y-4 text-left">
          <p className="text-xs text-navy-600 leading-relaxed">
            Are you sure you want to finalize and submit your assessment? Once submitted, your score and detailed answer review will be generated immediately.
          </p>

          {/* Stats summary table inside modal */}
          <div className="bg-navy-50/70 rounded-2xl p-4 border border-navy-100 space-y-2 text-xs">
            <div className="flex justify-between text-navy-700">
              <span>Total Questions:</span>
              <span className="font-bold text-navy-900">{totalQuestions}</span>
            </div>
            <div className="flex justify-between text-emerald-700 font-semibold">
              <span>Questions Answered:</span>
              <span>{answeredCount}</span>
            </div>
            {unansweredCount > 0 && (
              <div className="flex justify-between text-rose-600 font-semibold">
                <span>Unanswered Questions:</span>
                <span>{unansweredCount}</span>
              </div>
            )}
            {markedForReview.size > 0 && (
              <div className="flex justify-between text-amber-700 font-semibold">
                <span>Marked for Review:</span>
                <span>{markedForReview.size}</span>
              </div>
            )}
            <div className="flex justify-between text-navy-700 pt-2 border-t border-navy-200/60">
              <span>Time Remaining:</span>
              <span className="font-bold text-navy-900">{formattedTime}</span>
            </div>
          </div>

          {unansweredCount > 0 && (
            <div className="p-3 rounded-xl bg-amber-50 border border-amber-200 text-xs text-amber-800 flex items-start gap-2">
              <AlertTriangle className="w-4 h-4 text-amber-600 shrink-0 mt-0.5" />
              <span>You still have {unansweredCount} unanswered questions. They will be marked incorrect if submitted.</span>
            </div>
          )}

          <div className="flex items-center gap-3 pt-4 border-t border-navy-100">
            <Button
              variant="outline"
              className="flex-1"
              onClick={() => setIsSubmitModalOpen(false)}
              disabled={isSubmitting}
            >
              Keep Answering
            </Button>
            <Button
              variant="primary"
              className="flex-1"
              onClick={handleSubmitQuiz}
              isLoading={isSubmitting}
            >
              Yes, Submit Now
            </Button>
          </div>
        </div>
      </Modal>
    </div>
  );
};

export default TakeQuizPage;
