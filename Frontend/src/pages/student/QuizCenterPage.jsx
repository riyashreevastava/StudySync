import React, { useState, useMemo, useEffect } from 'react';
import { Link } from 'react-router-dom';
import {
  BrainCircuit,
  Search,
  Filter,
  Clock,
  HelpCircle,
  Trophy,
  History,
  Play,
  RotateCcw,
  CheckCircle2,
  TrendingUp,
  Award,
  ChevronRight,
  BookOpen
} from 'lucide-react';
import { Card, CardHeader, CardTitle, CardContent } from '../../components/ui/Card';
import StatCard from '../../components/ui/StatCard';
import Button from '../../components/ui/Button';
import Badge from '../../components/ui/Badge';
import EmptyState from '../../components/ui/EmptyState';
import LoadingSpinner from '../../components/ui/LoadingSpinner';
import { getQuizzes, getAttempts, getQuizSummaryStats } from '../../services/quizService';

const difficultyColors = {
  Easy: 'success',
  Medium: 'warning',
  Hard: 'danger',
};

const subjectBadgeColors = {
  'Data Structures': 'primary',
  'Operating Systems': 'secondary',
  'Database': 'success',
  'Computer Networks': 'warning',
  'Mathematics': 'danger',
};

export const QuizCenterPage = () => {
  const [searchQuery, setSearchQuery] = useState('');
  const [selectedSubject, setSelectedSubject] = useState('All');
  const [selectedDifficulty, setSelectedDifficulty] = useState('All');

  const [quizzes, setQuizzes] = useState([]);
  const [attempts, setAttempts] = useState([]);
  const [stats, setStats] = useState({
    totalAttempts: 0,
    averageScore: 0,
    bestSubject: 'None',
    totalTimeMinutes: 0,
    passedCount: 0,
  });
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [reloadKey, setReloadKey] = useState(0);

  useEffect(() => {
    let isMounted = true;
    const loadQuizCenterData = async () => {
      try {
        const [qList, attList, st] = await Promise.all([
          getQuizzes(),
          getAttempts(),
          getQuizSummaryStats(),
        ]);
        if (isMounted) {
          setQuizzes(qList || []);
          setAttempts(attList || []);
          if (st) setStats(st);
          setError('');
        }
      } catch (err) {
        if (isMounted) setError(err.message || 'Could not load Quiz Center data.');
      } finally {
        if (isMounted) setLoading(false);
      }
    };
    loadQuizCenterData();
    return () => {
      isMounted = false;
    };
  }, [reloadKey]);

  // Filter quizzes
  const filteredQuizzes = useMemo(() => {
    return quizzes.filter((quiz) => {
      const matchesSearch =
        quiz.title.toLowerCase().includes(searchQuery.toLowerCase()) ||
        (quiz.description || '').toLowerCase().includes(searchQuery.toLowerCase()) ||
        quiz.subject.toLowerCase().includes(searchQuery.toLowerCase());

      const matchesSubject = selectedSubject === 'All' || quiz.subject === selectedSubject;
      const matchesDifficulty = selectedDifficulty === 'All' || quiz.difficulty === selectedDifficulty;

      return matchesSearch && matchesSubject && matchesDifficulty;
    });
  }, [quizzes, searchQuery, selectedSubject, selectedDifficulty]);

  // Unique subjects for filter
  const subjects = ['All', ...new Set(quizzes.map((quiz) => quiz.subject).filter(Boolean))];
  const difficulties = ['All', ...new Set(quizzes.map((quiz) => quiz.difficulty).filter(Boolean))];

  // Map quizId to highest score
  const bestScoresMap = useMemo(() => {
    const map = {};
    attempts.forEach((att) => {
      if (!map[att.quizId] || att.score > map[att.quizId]) {
        map[att.quizId] = att.score;
      }
    });
    return map;
  }, [attempts]);

  if (loading) {
    return (
      <div className="py-24 flex flex-col items-center justify-center animate-fade-in">
        <LoadingSpinner size="xl" message="Loading academic quizzes and records..." />
      </div>
    );
  }

  if (error) {
    return <Card className="mx-auto max-w-xl p-8 text-center"><h1 className="text-xl font-bold text-navy-900">Quiz Center unavailable</h1><p role="alert" className="mt-2 text-sm text-rose-600">{error}</p><Button className="mt-4" variant="outline" onClick={() => { setLoading(true); setReloadKey((key) => key + 1); }}>Try again</Button></Card>;
  }

  return (
    <div className="space-y-6 md:space-y-8 animate-fade-in">
      {/* Page Header */}
      <div className="flex flex-col md:flex-row md:items-center justify-between gap-4">
        <div>
          <div className="flex items-center gap-2.5">
            <div className="w-10 h-10 rounded-2xl bg-primary-50 text-primary-600 flex items-center justify-center border border-primary-100 shadow-soft">
              <BrainCircuit className="w-5 h-5" />
            </div>
            <div>
              <h1 className="text-2xl md:text-3xl font-extrabold text-navy-900 tracking-tight">
                Quiz Center
              </h1>
              <p className="text-xs md:text-sm text-navy-500 mt-0.5">
                Challenge your comprehension, reinforce key concepts, and benchmark your subject mastery.
              </p>
            </div>
          </div>
        </div>

        {/* Action Header Button */}
        <div className="flex items-center gap-3">
          <Link to="/quiz/history">
            <Button variant="outline" size="sm" icon={History}>
              Quiz History
            </Button>
          </Link>
        </div>
      </div>

      {/* Performance Summary 4 Stat Cards */}
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4 md:gap-5">
        <StatCard
          title="Quizzes Taken"
          value={stats.totalAttempts.toString()}
          subtitle={`${stats.passedCount} completed with score ≥ 60%`}
          icon={CheckCircle2}
          color="blue"
        />
        <StatCard
          title="Average Score"
          value={`${stats.averageScore}%`}
          subtitle="Cumulative accuracy across all tests"
          icon={TrendingUp}
          color="green"
        />
        <StatCard
          title="Best Subject"
          value={stats.bestSubject}
          subtitle="Highest scoring course discipline"
          icon={Award}
          color="purple"
        />
        <StatCard
          title="Practice Time"
          value={`${stats.totalTimeMinutes}m`}
          subtitle="Total invested in assessment tests"
          icon={Clock}
          color="orange"
        />
      </div>

      {/* Search and Filters Section */}
      <Card className="p-4 md:p-5">
        <div className="flex flex-col md:flex-row items-stretch md:items-center justify-between gap-4">
          {/* Search Box */}
          <div className="relative flex-1">
            <div className="absolute left-3.5 top-1/2 -translate-y-1/2 text-navy-400 pointer-events-none">
              <Search className="w-4 h-4" />
            </div>
            <input
              type="text"
              value={searchQuery}
              onChange={(e) => setSearchQuery(e.target.value)}
              placeholder="Search quizzes by title, subject or topic..."
              className="w-full h-10 pl-10 pr-4 text-xs md:text-sm bg-navy-50/70 border border-navy-200/80 rounded-xl text-navy-900 placeholder:text-navy-400 focus:outline-none focus:ring-2 focus:ring-primary-500/20 focus:border-primary-500 focus:bg-white transition-all"
            />
            {searchQuery && (
              <button
                type="button"
                onClick={() => setSearchQuery('')}
                className="absolute right-3 top-1/2 -translate-y-1/2 text-xs text-navy-400 hover:text-navy-700"
              >
                Clear
              </button>
            )}
          </div>

          {/* Difficulty Dropdown */}
          <div className="flex items-center gap-2">
            <span className="text-xs font-semibold text-navy-500 flex items-center gap-1 shrink-0">
              <Filter className="w-3.5 h-3.5" /> Difficulty:
            </span>
            <select
              value={selectedDifficulty}
              onChange={(e) => setSelectedDifficulty(e.target.value)}
              className="h-10 text-xs font-semibold text-navy-700 bg-white border border-navy-200 rounded-xl px-3 focus:outline-none focus:ring-2 focus:ring-primary-500/20"
            >
              {difficulties.map((diff) => (
                <option key={diff} value={diff}>
                  {diff === 'All' ? 'All Difficulties' : diff}
                </option>
              ))}
            </select>
          </div>
        </div>

        {/* Subject Pills */}
        <div className="flex items-center gap-2 overflow-x-auto pt-3 border-t border-navy-100/60 mt-3 pb-1">
          <span className="text-xs font-semibold text-navy-400 mr-1 shrink-0">Subject:</span>
          {subjects.map((sub) => (
            <button
              key={sub}
              type="button"
              onClick={() => setSelectedSubject(sub)}
              className={`px-3 py-1.5 rounded-xl text-xs font-semibold whitespace-nowrap transition-all duration-150 ${
                selectedSubject === sub
                  ? 'bg-primary-600 text-white shadow-sm'
                  : 'bg-navy-50 text-navy-600 hover:bg-navy-100 hover:text-navy-900'
              }`}
            >
              {sub}
            </button>
          ))}
        </div>
      </Card>

      {/* Available Quizzes Grid */}
      <div>
        <div className="flex items-center justify-between mb-4">
          <div>
            <h2 className="text-lg font-bold text-navy-900">Available Quizzes</h2>
            <p className="text-xs text-navy-500">
              Showing {filteredQuizzes.length} of {quizzes.length} available assessments
            </p>
          </div>
        </div>

        {filteredQuizzes.length === 0 ? (
          <EmptyState
            icon={BrainCircuit}
            title="No quizzes match your filter criteria"
            description="Try modifying your search keywords or resetting your subject and difficulty filters."
            actionText="Reset Filters"
            onAction={() => {
              setSearchQuery('');
              setSelectedSubject('All');
              setSelectedDifficulty('All');
            }}
          />
        ) : (
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-5">
            {filteredQuizzes.map((quiz) => {
              const bestScore = bestScoresMap[quiz.id];
              return (
                <Card
                  key={quiz.id}
                  hover
                  className="flex flex-col justify-between overflow-hidden border border-navy-100/80 shadow-soft"
                >
                  <div className="p-5">
                    {/* Badges row */}
                    <div className="flex items-center justify-between gap-2 mb-3">
                      <Badge variant={subjectBadgeColors[quiz.subject] || 'primary'} size="sm">
                        {quiz.subject}
                      </Badge>
                      <Badge variant={difficultyColors[quiz.difficulty] || 'neutral'} size="sm" dot>
                        {quiz.difficulty}
                      </Badge>
                    </div>

                    {/* Quiz Title */}
                    <h3 className="text-base font-bold text-navy-900 leading-snug line-clamp-2">
                      {quiz.title}
                    </h3>

                    {/* Description */}
                    <p className="text-xs text-navy-500 mt-2 line-clamp-2 leading-relaxed">
                      {quiz.description}
                    </p>

                    {/* Details Row */}
                    <div className="grid grid-cols-2 gap-2 mt-4 pt-3 border-t border-navy-100/70 text-xs text-navy-600">
                      <div className="flex items-center gap-1.5">
                        <HelpCircle className="w-3.5 h-3.5 text-navy-400 shrink-0" />
                        <span>{quiz.questionsCount || quiz.totalQuestions || 5} Questions</span>
                      </div>
                      <div className="flex items-center gap-1.5">
                        <Clock className="w-3.5 h-3.5 text-navy-400 shrink-0" />
                        <span>{quiz.durationMinutes} Minutes</span>
                      </div>
                    </div>
                  </div>

                  {/* Card Footer / Action */}
                  <div className="p-4 bg-navy-50/40 border-t border-navy-100/80 flex items-center justify-between gap-3">
                    <div className="text-xs">
                      {bestScore !== undefined ? (
                        <span className="font-semibold text-emerald-600 flex items-center gap-1">
                          <Trophy className="w-3.5 h-3.5" /> Best: {bestScore}%
                        </span>
                      ) : (
                        <span className="text-navy-400 font-medium">Not taken yet</span>
                      )}
                    </div>

                    <Link to={`/quiz/take/${quiz.id}`}>
                      <Button variant="primary" size="sm" icon={Play} iconPosition="right">
                        Start Quiz
                      </Button>
                    </Link>
                  </div>
                </Card>
              );
            })}
          </div>
        )}
      </div>

      {/* Recent Attempts Section */}
      <Card className="overflow-hidden">
        <CardHeader className="border-b border-navy-100/80 pb-4">
          <div className="flex items-center gap-2">
            <CardTitle>Recent Quiz Attempts</CardTitle>
            <Badge variant="primary" size="sm">
              {attempts.length} Total
            </Badge>
          </div>
          <Link
            to="/quiz/history"
            className="text-xs font-semibold text-primary-600 hover:text-primary-700 flex items-center gap-1 hover:underline"
          >
            <span>View Full History</span>
            <ChevronRight className="w-3.5 h-3.5" />
          </Link>
        </CardHeader>

        <CardContent className="p-0">
          {attempts.length === 0 ? (
            <div className="p-8 text-center text-xs text-navy-400">
              No recent attempts found. Start a quiz above to track your progress!
            </div>
          ) : (
            <div className="divide-y divide-navy-100/70 overflow-x-auto">
              {attempts.slice(0, 4).map((attempt) => {
                const dateStr = new Date(attempt.completedAt).toLocaleDateString('en-US', {
                  month: 'short',
                  day: 'numeric',
                  hour: '2-digit',
                  minute: '2-digit',
                });
                const isPassed = attempt.score >= 60;

                return (
                  <div
                    key={attempt.attemptId}
                    className="p-4 md:px-6 flex flex-col sm:flex-row sm:items-center justify-between gap-3 hover:bg-navy-50/50 transition-colors"
                  >
                    <div className="flex items-start gap-3 min-w-0">
                      <div
                        className={`w-10 h-10 rounded-xl flex items-center justify-center font-bold text-xs shrink-0 ${
                          isPassed
                            ? 'bg-emerald-50 text-emerald-700 border border-emerald-200'
                            : 'bg-rose-50 text-rose-700 border border-rose-200'
                        }`}
                      >
                        {attempt.score}%
                      </div>
                      <div className="min-w-0">
                        <div className="flex items-center gap-2">
                          <p className="text-xs md:text-sm font-bold text-navy-900 truncate">
                            {attempt.quizTitle}
                          </p>
                          <Badge variant={subjectBadgeColors[attempt.subject] || 'neutral'} size="sm">
                            {attempt.subject}
                          </Badge>
                        </div>
                        <p className="text-[11px] text-navy-400 mt-0.5">
                          {attempt.correctCount} of {attempt.totalQuestions} correct • Time spent:{' '}
                          {Math.floor(attempt.timeSpentSeconds / 60)}m {attempt.timeSpentSeconds % 60}s • {dateStr}
                        </p>
                      </div>
                    </div>

                    <div className="flex items-center gap-2 shrink-0 self-end sm:self-auto">
                      <Link to={`/quiz/results/${attempt.attemptId}`}>
                        <Button variant="outline" size="sm" className="text-xs">
                          View Results
                        </Button>
                      </Link>
                      <Link to={`/quiz/take/${attempt.quizId}`}>
                        <Button variant="subtle" size="sm" icon={RotateCcw} className="text-xs">
                          Retry
                        </Button>
                      </Link>
                    </div>
                  </div>
                );
              })}
            </div>
          )}
        </CardContent>
      </Card>
    </div>
  );
};

export default QuizCenterPage;
