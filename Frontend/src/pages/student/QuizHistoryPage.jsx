import React, { useState, useMemo, useEffect } from 'react';
import { Link } from 'react-router-dom';
import {
  History,
  Search,
  Filter,
  CheckCircle2,
  TrendingUp,
  Award,
  Clock,
  RotateCcw,
  ArrowLeft,
  ChevronRight,
  BrainCircuit,
  Calendar,
  ExternalLink
} from 'lucide-react';
import { Card, CardHeader, CardTitle, CardContent } from '../../components/ui/Card';
import StatCard from '../../components/ui/StatCard';
import Button from '../../components/ui/Button';
import Badge from '../../components/ui/Badge';
import EmptyState from '../../components/ui/EmptyState';
import LoadingSpinner from '../../components/ui/LoadingSpinner';
import { getAttempts, getQuizSummaryStats } from '../../services/quizService';

const subjectBadgeColors = {
  'Data Structures': 'primary',
  'Operating Systems': 'secondary',
  'Database': 'success',
  'Computer Networks': 'warning',
  'Mathematics': 'danger',
};

export const QuizHistoryPage = () => {
  const [searchQuery, setSearchQuery] = useState('');
  const [selectedSubject, setSelectedSubject] = useState('All');
  const [selectedScoreFilter, setSelectedScoreFilter] = useState('All'); // 'All' | 'Passed' | 'Failed'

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
    const loadHistoryData = async () => {
      try {
        setLoading(true);
        const [attList, st] = await Promise.all([
          getAttempts(),
          getQuizSummaryStats(),
        ]);
        if (isMounted) {
          setAttempts(attList || []);
          if (st) setStats(st);
          setError('');
        }
      } catch (err) {
        if (isMounted) setError(err.message || 'Could not load quiz history.');
      } finally {
        if (isMounted) setLoading(false);
      }
    };
    loadHistoryData();
    return () => {
      isMounted = false;
    };
  }, [reloadKey]);

  const subjects = ['All', ...new Set(attempts.map((attempt) => attempt.subject).filter(Boolean))];

  const filteredAttempts = useMemo(() => {
    return attempts.filter((att) => {
      const matchesSearch =
        att.quizTitle?.toLowerCase().includes(searchQuery.toLowerCase()) ||
        att.subject?.toLowerCase().includes(searchQuery.toLowerCase());

      const matchesSubject = selectedSubject === 'All' || att.subject === selectedSubject;
      const matchesScore =
        selectedScoreFilter === 'All'
          ? true
          : selectedScoreFilter === 'Passed'
          ? att.score >= 60
          : att.score < 60;

      return matchesSearch && matchesSubject && matchesScore;
    });
  }, [attempts, searchQuery, selectedSubject, selectedScoreFilter]);

  // Highest score attained
  const highestScore = useMemo(() => {
    if (attempts.length === 0) return 0;
    return Math.max(...attempts.map((a) => a.score || 0));
  }, [attempts]);

  if (loading) {
    return (
      <div className="py-24 flex flex-col items-center justify-center animate-fade-in">
        <LoadingSpinner size="xl" message="Loading historical assessment logs..." />
      </div>
    );
  }

  if (error) {
    return <Card className="mx-auto max-w-xl p-8 text-center"><h1 className="text-xl font-bold text-navy-900">Quiz history unavailable</h1><p role="alert" className="mt-2 text-sm text-rose-600">{error}</p><Button className="mt-4" variant="outline" onClick={() => { setLoading(true); setReloadKey((key) => key + 1); }}>Try again</Button></Card>;
  }

  return (
    <div className="space-y-6 md:space-y-8 animate-fade-in max-w-7xl mx-auto">
      {/* Header */}
      <div className="flex flex-col md:flex-row md:items-center justify-between gap-4">
        <div>
          <div className="flex items-center gap-2.5">
            <div className="w-10 h-10 rounded-2xl bg-primary-50 text-primary-600 flex items-center justify-center border border-primary-100 shadow-soft">
              <History className="w-5 h-5" />
            </div>
            <div>
              <h1 className="text-2xl md:text-3xl font-extrabold text-navy-900 tracking-tight">
                Quiz History & Records
              </h1>
              <p className="text-xs md:text-sm text-navy-500 mt-0.5">
                Audit your lifetime assessment logs, track performance trends over time, and revisit solutions.
              </p>
            </div>
          </div>
        </div>

        <div className="flex items-center gap-3">
          <Link to="/quiz">
            <Button variant="primary" size="sm" icon={BrainCircuit}>
              Quiz Center
            </Button>
          </Link>
        </div>
      </div>

      {/* Stats Row */}
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4 md:gap-5">
        <StatCard
          title="Total Attempts"
          value={stats.totalAttempts.toString()}
          subtitle={`${stats.passedCount} successfully passed`}
          icon={CheckCircle2}
          color="blue"
        />
        <StatCard
          title="Average Score"
          value={`${stats.averageScore}%`}
          subtitle="Across all practice assessments"
          icon={TrendingUp}
          color="green"
        />
        <StatCard
          title="Personal Best"
          value={`${highestScore}%`}
          subtitle="Highest examination score"
          icon={Award}
          color="purple"
        />
        <StatCard
          title="Time Invested"
          value={`${stats.totalTimeMinutes}m`}
          subtitle="Accumulated test practice duration"
          icon={Clock}
          color="orange"
        />
      </div>

      {/* Filter and Search Bar */}
      <Card className="p-4 md:p-5">
        <div className="flex flex-col md:flex-row items-stretch md:items-center justify-between gap-4">
          {/* Search */}
          <div className="relative flex-1">
            <div className="absolute left-3.5 top-1/2 -translate-y-1/2 text-navy-400 pointer-events-none">
              <Search className="w-4 h-4" />
            </div>
            <input
              type="text"
              value={searchQuery}
              onChange={(e) => setSearchQuery(e.target.value)}
              placeholder="Search past attempts by quiz title or subject..."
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

          {/* Subject Filter */}
          <div className="flex items-center gap-3">
            <div className="flex items-center gap-2">
              <span className="text-xs font-semibold text-navy-500 shrink-0">Subject:</span>
              <select
                value={selectedSubject}
                onChange={(e) => setSelectedSubject(e.target.value)}
                className="h-10 text-xs font-semibold text-navy-700 bg-white border border-navy-200 rounded-xl px-3 focus:outline-none focus:ring-2 focus:ring-primary-500/20"
              >
                {subjects.map((sub) => (
                  <option key={sub} value={sub}>
                    {sub}
                  </option>
                ))}
              </select>
            </div>

            {/* Score Filter */}
            <div className="flex items-center gap-2">
              <span className="text-xs font-semibold text-navy-500 shrink-0">Outcome:</span>
              <select
                value={selectedScoreFilter}
                onChange={(e) => setSelectedScoreFilter(e.target.value)}
                className="h-10 text-xs font-semibold text-navy-700 bg-white border border-navy-200 rounded-xl px-3 focus:outline-none focus:ring-2 focus:ring-primary-500/20"
              >
                <option value="All">All Outcomes</option>
                <option value="Passed">Passed (≥60%)</option>
                <option value="Failed">Needs Improvement (&lt;60%)</option>
              </select>
            </div>
          </div>
        </div>
      </Card>

      {/* Attempts Table / List */}
      <Card className="overflow-hidden">
        <CardHeader className="border-b border-navy-100/80 pb-4">
          <div className="flex items-center gap-2">
            <CardTitle>Historical Attempts Log</CardTitle>
            <Badge variant="primary" size="sm">
              {filteredAttempts.length} Records
            </Badge>
          </div>
        </CardHeader>

        <CardContent className="p-0">
          {filteredAttempts.length === 0 ? (
            <div className="p-12 text-center">
              <EmptyState
                icon={History}
                title="No quiz history found"
                description={
                  searchQuery || selectedSubject !== 'All'
                    ? 'No records match your filter criteria.'
                    : 'You haven’t completed any quizzes yet. Head to the Quiz Center to take your first assessment.'
                }
                actionText="Go to Quiz Center"
                onAction={() => window.location.assign('/quiz')}
              />
            </div>
          ) : (
            <div className="overflow-x-auto">
              <table className="w-full text-left text-xs">
                <thead className="bg-navy-50/60 text-navy-500 font-semibold uppercase tracking-wider text-[10px] border-b border-navy-100">
                  <tr>
                    <th className="py-3 px-6">Quiz Assessment</th>
                    <th className="py-3 px-4">Subject</th>
                    <th className="py-3 px-4">Date Completed</th>
                    <th className="py-3 px-4">Duration</th>
                    <th className="py-3 px-4">Score</th>
                    <th className="py-3 px-6 text-right">Actions</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-navy-100/70">
                  {filteredAttempts.map((attempt) => {
                    const isPassed = attempt.score >= 60;
                    const dateFormatted = new Date(attempt.completedAt).toLocaleDateString('en-US', {
                      month: 'short',
                      day: 'numeric',
                      year: 'numeric',
                      hour: '2-digit',
                      minute: '2-digit',
                    });
                    const durationStr = `${Math.floor(attempt.timeSpentSeconds / 60)}m ${attempt.timeSpentSeconds % 60}s`;

                    return (
                      <tr
                        key={attempt.attemptId}
                        className="hover:bg-navy-50/50 transition-colors group"
                      >
                        {/* Title */}
                        <td className="py-4 px-6 font-bold text-navy-900 max-w-xs truncate">
                          <Link
                            to={`/quiz/results/${attempt.attemptId}`}
                            className="hover:text-primary-600 transition-colors"
                          >
                            {attempt.quizTitle}
                          </Link>
                          <span className="block text-[11px] text-navy-400 font-normal mt-0.5">
                            {attempt.correctCount} of {attempt.totalQuestions} questions correct
                          </span>
                        </td>

                        {/* Subject */}
                        <td className="py-4 px-4 whitespace-nowrap">
                          <Badge variant={subjectBadgeColors[attempt.subject] || 'neutral'} size="sm">
                            {attempt.subject}
                          </Badge>
                        </td>

                        {/* Date */}
                        <td className="py-4 px-4 text-navy-500 whitespace-nowrap">
                          {dateFormatted}
                        </td>

                        {/* Duration */}
                        <td className="py-4 px-4 text-navy-600 font-medium whitespace-nowrap">
                          {durationStr}
                        </td>

                        {/* Score */}
                        <td className="py-4 px-4 whitespace-nowrap">
                          <div className="flex items-center gap-2">
                            <span
                              className={`px-2.5 py-1 rounded-xl text-xs font-extrabold ${
                                isPassed
                                  ? 'bg-emerald-50 text-emerald-700 border border-emerald-200'
                                  : 'bg-rose-50 text-rose-700 border border-rose-200'
                              }`}
                            >
                              {attempt.score}%
                            </span>
                            <span className="text-[11px] font-semibold text-navy-400">
                              {isPassed ? 'Passed' : 'Failed'}
                            </span>
                          </div>
                        </td>

                        {/* Actions */}
                        <td className="py-4 px-6 text-right whitespace-nowrap">
                          <div className="flex items-center justify-end gap-2">
                            <Link to={`/quiz/results/${attempt.attemptId}`}>
                              <Button variant="outline" size="sm" className="text-xs">
                                Review
                              </Button>
                            </Link>
                            <Link to={`/quiz/take/${attempt.quizId}`}>
                              <Button
                                variant="subtle"
                                size="sm"
                                icon={RotateCcw}
                                className="text-xs"
                                title="Retake Quiz"
                              >
                                Retake
                              </Button>
                            </Link>
                          </div>
                        </td>
                      </tr>
                    );
                  })}
                </tbody>
              </table>
            </div>
          )}
        </CardContent>
      </Card>
    </div>
  );
};

export default QuizHistoryPage;
