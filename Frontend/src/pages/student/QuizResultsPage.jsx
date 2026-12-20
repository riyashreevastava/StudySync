import React, { useMemo, useState, useEffect } from 'react';
import { useParams, Link } from 'react-router-dom';
import {
  Trophy,
  CheckCircle2,
  XCircle,
  Clock,
  RotateCcw,
  ArrowLeft,
  History,
  AlertCircle,
  HelpCircle,
  Bookmark,
  Share2,
  Check,
  ChevronRight
} from 'lucide-react';
import { Card, CardHeader, CardTitle, CardContent } from '../../components/ui/Card';
import Button from '../../components/ui/Button';
import Badge from '../../components/ui/Badge';
import LoadingSpinner from '../../components/ui/LoadingSpinner';
import { getAttemptResults } from '../../services/quizService';

export const QuizResultsPage = () => {
  const { attemptId } = useParams();
  const [attempt, setAttempt] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [reloadKey, setReloadKey] = useState(0);
  const [filterType, setFilterType] = useState('all'); // 'all' | 'correct' | 'incorrect' | 'marked'

  useEffect(() => {
    let isMounted = true;
    const fetchResults = async () => {
      try {
        setLoading(true);
        setError('');
        setAttempt(null);
        const data = await getAttemptResults(attemptId);
        if (isMounted) setAttempt(data);
      } catch (err) {
        if (isMounted) setError(err.message || 'Could not load this quiz result.');
      } finally {
        if (isMounted) setLoading(false);
      }
    };
    fetchResults();
    return () => {
      isMounted = false;
    };
  }, [attemptId, reloadKey]);

  // Unified question review list
  const reviewItems = useMemo(() => {
    if (!attempt) return [];

    if (attempt.questionsReview && attempt.questionsReview.length > 0) {
      return attempt.questionsReview.map((qr) => ({
        id: qr.questionId,
        questionText: qr.questionText,
        explanation: qr.explanation,
        selectedOptionId: qr.selectedOptionId,
        correctOptionId: qr.correctOptionId,
        isCorrect: Boolean(qr.isCorrect),
        isMarkedForReview: Boolean(qr.isMarkedForReview),
        options: qr.options.map((opt) => ({
          id: opt.id,
          text: opt.optionText,
          isCorrect: Boolean(opt.isCorrect),
          isSelected: opt.id === qr.selectedOptionId,
        })),
      }));
    }

    return [];
  }, [attempt]);

  if (loading) {
    return (
      <div className="py-24 flex flex-col items-center justify-center animate-fade-in">
        <LoadingSpinner size="xl" message="Fetching verified evaluation results & explanations..." />
      </div>
    );
  }

  if (!attempt) {
    return (
      <div className="max-w-xl mx-auto py-12 text-center animate-fade-in">
        <div className="w-16 h-16 rounded-3xl bg-rose-50 text-rose-500 mx-auto flex items-center justify-center mb-4 border border-rose-100">
          <AlertCircle className="w-8 h-8" />
        </div>
        <h2 className="text-xl font-bold text-navy-900">Attempt Record Not Found</h2>
        <p role="alert" className="text-xs text-navy-500 mt-1 mb-6">
          {error || `Could not retrieve results for the specified quiz attempt ID (${attemptId}).`}
        </p>
        <div className="flex items-center justify-center gap-3">
          {error && <Button variant="outline" onClick={() => { setLoading(true); setReloadKey((key) => key + 1); }}>Try again</Button>}
          <Link to="/quiz">
            <Button variant="outline" icon={ArrowLeft}>
              Back to Quiz Center
            </Button>
          </Link>
          <Link to="/quiz/history">
            <Button variant="primary" icon={History}>
              View Past Attempts
            </Button>
          </Link>
        </div>
      </div>
    );
  }

  const isPassed = (attempt.score || 0) >= 60;
  const totalQuestions = attempt.totalQuestions || reviewItems.length;
  const correctCount = attempt.correctCount ?? reviewItems.filter((q) => q.isCorrect).length;
  const incorrectCount = attempt.incorrectCount ?? (totalQuestions - correctCount);
  const timeSpentSeconds = attempt.timeSpentSeconds || 0;

  // Format time spent
  const minutes = Math.floor(timeSpentSeconds / 60);
  const seconds = timeSpentSeconds % 60;
  const formattedDuration = `${minutes > 0 ? `${minutes}m ` : ''}${seconds}s`;

  // Filter questions
  const filteredQuestions = reviewItems.filter((q) => {
    if (filterType === 'correct') return q.isCorrect;
    if (filterType === 'incorrect') return !q.isCorrect;
    if (filterType === 'marked') return q.isMarkedForReview;
    return true;
  });

  const optionLetters = ['A', 'B', 'C', 'D'];

  return (
    <div className="space-y-6 max-w-5xl mx-auto animate-fade-in">
      {/* Navigation Breadcrumb */}
      <div className="flex items-center gap-2 text-xs text-navy-400">
        <Link to="/quiz" className="hover:text-primary-600 transition-colors">
          Quiz Center
        </Link>
        <span>/</span>
        <Link to="/quiz/history" className="hover:text-primary-600 transition-colors">
          History
        </Link>
        <span>/</span>
        <span className="font-semibold text-navy-800">Results Analysis</span>
      </div>

      {/* Hero Score Card */}
      <Card className="p-6 md:p-8 overflow-hidden relative border border-navy-100/80 shadow-card">
        <div className="flex flex-col md:flex-row items-center justify-between gap-6">
          <div className="flex flex-col sm:flex-row items-center gap-6 text-center sm:text-left">
            {/* Score Ring / Pill */}
            <div
              className={`w-28 h-28 rounded-3xl flex flex-col items-center justify-center border-2 shrink-0 shadow-soft ${
                isPassed
                  ? 'bg-emerald-50/70 border-emerald-300 text-emerald-700'
                  : 'bg-rose-50/70 border-rose-300 text-rose-700'
              }`}
            >
              <span className="text-3xl font-extrabold tracking-tight">{attempt.score}%</span>
              <span className="text-[11px] font-bold uppercase tracking-wider mt-0.5">
                {isPassed ? 'Passed' : 'Needs Work'}
              </span>
            </div>

            <div>
              <div className="flex items-center justify-center sm:justify-start gap-2 mb-1.5">
                <Badge variant={isPassed ? 'success' : 'danger'} size="sm" dot>
                  {isPassed ? 'Assessment Completed' : 'Below Target Score'}
                </Badge>
                <Badge variant="primary" size="sm">
                  {attempt.subject}
                </Badge>
              </div>

              <h1 className="text-xl md:text-2xl font-extrabold text-navy-900 tracking-tight">
                {attempt.quizTitle}
              </h1>

              <p className="text-xs md:text-sm text-navy-500 mt-1">
                Completed on{' '}
                {attempt.completedAt
                  ? new Date(attempt.completedAt).toLocaleDateString('en-US', {
                      month: 'long',
                      day: 'numeric',
                      year: 'numeric',
                      hour: '2-digit',
                      minute: '2-digit',
                    })
                  : 'Recent Session'}
              </p>
            </div>
          </div>

          {/* Action Buttons */}
          <div className="flex flex-wrap items-center gap-3">
            <Link to={`/quiz/take/${attempt.quizId}`}>
              <Button variant="primary" size="sm" icon={RotateCcw}>
                Retry Quiz
              </Button>
            </Link>
            <Link to="/quiz">
              <Button variant="outline" size="sm" icon={ArrowLeft}>
                Quiz Center
              </Button>
            </Link>
          </div>
        </div>

        {/* Quick Stats Grid */}
        <div className="grid grid-cols-2 sm:grid-cols-4 gap-3 mt-8 pt-6 border-t border-navy-100/80">
          <div className="p-3.5 rounded-2xl bg-navy-50/50 border border-navy-100/80 text-center">
            <p className="text-[11px] font-semibold text-navy-500 uppercase">Correct</p>
            <p className="text-xl font-extrabold text-emerald-600 mt-0.5">
              {correctCount} / {totalQuestions}
            </p>
          </div>

          <div className="p-3.5 rounded-2xl bg-navy-50/50 border border-navy-100/80 text-center">
            <p className="text-[11px] font-semibold text-navy-500 uppercase">Incorrect</p>
            <p className="text-xl font-extrabold text-rose-600 mt-0.5">
              {incorrectCount} / {totalQuestions}
            </p>
          </div>

          <div className="p-3.5 rounded-2xl bg-navy-50/50 border border-navy-100/80 text-center">
            <p className="text-[11px] font-semibold text-navy-500 uppercase">Time Spent</p>
            <p className="text-xl font-extrabold text-navy-900 mt-0.5">
              {formattedDuration}
            </p>
          </div>

          <div className="p-3.5 rounded-2xl bg-navy-50/50 border border-navy-100/80 text-center">
            <p className="text-[11px] font-semibold text-navy-500 uppercase">Accuracy</p>
            <p className="text-xl font-extrabold text-primary-600 mt-0.5">
              {attempt.score}%
            </p>
          </div>
        </div>
      </Card>

      {/* Question Review Section */}
      <div className="space-y-4">
        <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-3">
          <div>
            <h2 className="text-lg font-bold text-navy-900">Question-by-Question Review</h2>
            <p className="text-xs text-navy-500">
              Analyze your selections, check correct answers, and read in-depth explanations.
            </p>
          </div>

          {/* Filter Pills */}
          <div className="flex items-center gap-1.5 p-1 bg-navy-50 rounded-xl border border-navy-100 self-start sm:self-auto overflow-x-auto">
            <button
              type="button"
              onClick={() => setFilterType('all')}
              className={`px-2.5 py-1 text-xs font-semibold rounded-lg transition-colors whitespace-nowrap ${
                filterType === 'all'
                  ? 'bg-white text-navy-900 shadow-sm'
                  : 'text-navy-500 hover:text-navy-900'
              }`}
            >
              All ({reviewItems.length})
            </button>
            <button
              type="button"
              onClick={() => setFilterType('correct')}
              className={`px-2.5 py-1 text-xs font-semibold rounded-lg transition-colors whitespace-nowrap ${
                filterType === 'correct'
                  ? 'bg-white text-emerald-700 shadow-sm'
                  : 'text-navy-500 hover:text-emerald-700'
              }`}
            >
              Correct ({correctCount})
            </button>
            <button
              type="button"
              onClick={() => setFilterType('incorrect')}
              className={`px-2.5 py-1 text-xs font-semibold rounded-lg transition-colors whitespace-nowrap ${
                filterType === 'incorrect'
                  ? 'bg-white text-rose-700 shadow-sm'
                  : 'text-navy-500 hover:text-rose-700'
              }`}
            >
              Incorrect ({incorrectCount})
            </button>
          </div>
        </div>

        {/* Question Cards */}
        {filteredQuestions.map((q, idx) => {
          return (
            <Card
              key={q.id || idx}
              className={`p-5 md:p-6 border transition-all ${
                q.isCorrect
                  ? 'border-emerald-200/80 hover:border-emerald-300'
                  : 'border-rose-200/80 hover:border-rose-300'
              }`}
            >
              {/* Question header */}
              <div className="flex items-start justify-between gap-3 pb-3 border-b border-navy-100/70">
                <div className="flex items-center gap-2">
                  <span className="text-xs font-bold text-navy-500">Question {idx + 1}</span>
                  {q.isCorrect ? (
                    <Badge variant="success" size="sm">
                      <Check className="w-3 h-3" /> Correct
                    </Badge>
                  ) : (
                    <Badge variant="danger" size="sm">
                      <XCircle className="w-3 h-3" /> Incorrect
                    </Badge>
                  )}
                  {q.isMarkedForReview && (
                    <Badge variant="warning" size="sm">
                      <Bookmark className="w-3 h-3" /> Marked
                    </Badge>
                  )}
                </div>

                <span className="text-xs text-navy-400 font-medium">
                  {q.isCorrect ? '+1.0 Mark' : '0.0 Marks'}
                </span>
              </div>

              {/* Question prompt */}
              <div className="my-4">
                <p className="text-sm md:text-base font-bold text-navy-900 leading-relaxed">
                  {q.questionText}
                </p>
              </div>

              {/* Options breakdown */}
              <div className="space-y-2.5 my-4">
                {q.options.map((opt, optIdx) => {
                  let optCardStyles = 'bg-white border-navy-200/80 text-navy-800';
                  let pillStyles = 'bg-navy-100 text-navy-600';

                  if (opt.isCorrect) {
                    optCardStyles = 'bg-emerald-50/80 border-emerald-400 text-emerald-950 font-semibold ring-1 ring-emerald-300';
                    pillStyles = 'bg-emerald-600 text-white';
                  } else if (opt.isSelected && !opt.isCorrect) {
                    optCardStyles = 'bg-rose-50/80 border-rose-300 text-rose-950 font-semibold ring-1 ring-rose-200';
                    pillStyles = 'bg-rose-600 text-white';
                  }

                  return (
                    <div
                      key={opt.id || optIdx}
                      className={`flex items-start gap-3 p-3.5 rounded-2xl border transition-all ${optCardStyles}`}
                    >
                      <div
                        className={`w-6 h-6 rounded-lg flex items-center justify-center font-bold text-xs shrink-0 ${pillStyles}`}
                      >
                        {optionLetters[optIdx]}
                      </div>

                      <div className="flex-1 text-xs md:text-sm pt-0.5 leading-relaxed">
                        {opt.text}
                      </div>

                      {/* Status Badges */}
                      <div className="flex items-center gap-1.5 shrink-0 pt-0.5">
                        {opt.isCorrect && (
                          <span className="text-[11px] font-bold text-emerald-700 bg-emerald-100 px-2 py-0.5 rounded-lg flex items-center gap-1">
                            <Check className="w-3 h-3" /> Correct Answer
                          </span>
                        )}
                        {opt.isSelected && !opt.isCorrect && (
                          <span className="text-[11px] font-bold text-rose-700 bg-rose-100 px-2 py-0.5 rounded-lg flex items-center gap-1">
                            <XCircle className="w-3 h-3" /> Your Choice
                          </span>
                        )}
                        {opt.isSelected && opt.isCorrect && (
                          <span className="text-[11px] font-bold text-emerald-700 bg-emerald-100 px-2 py-0.5 rounded-lg flex items-center gap-1">
                            <CheckCircle2 className="w-3 h-3" /> Your Choice
                          </span>
                        )}
                      </div>
                    </div>
                  );
                })}
              </div>

              {/* Explanation Box */}
              {q.explanation && (
                <div className="mt-4 p-4 rounded-2xl bg-navy-50/70 border border-navy-100/90 text-xs text-navy-700">
                  <div className="flex items-center gap-1.5 font-bold text-primary-700 mb-1">
                    <HelpCircle className="w-3.5 h-3.5" />
                    <span>Explanation & Key Concepts</span>
                  </div>
                  <p className="leading-relaxed pl-5 text-navy-600">{q.explanation}</p>
                </div>
              )}
            </Card>
          );
        })}
      </div>
    </div>
  );
};

export default QuizResultsPage;
