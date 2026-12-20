import React from 'react';
import { Routes, Route, Navigate } from 'react-router-dom';

// Layouts
import AppLayout from '../components/layout/AppLayout';
import AdminLayout from '../components/layout/AdminLayout';

// Auth Pages
import LoginPage from '../pages/auth/LoginPage';
import SignupPage from '../pages/auth/SignupPage';
import ForgotPasswordPage from '../pages/auth/ForgotPasswordPage';

// Student Pages
import DashboardPage from '../pages/student/DashboardPage';
import { AnalyticsPage, ReportsPage, AchievementsPage, SettingsPage, FeedbackPage, AdminFeedbackPage } from '../pages/student/InsightsPages';
import StudentProfilePage from '../pages/student/StudentProfilePage';
import QuizCenterPage from '../pages/student/QuizCenterPage';
import TakeQuizPage from '../pages/student/TakeQuizPage';
import QuizResultsPage from '../pages/student/QuizResultsPage';
import QuizHistoryPage from '../pages/student/QuizHistoryPage';
import CVBuilderPage from '../pages/student/CVBuilderPage';
import CVEditorPage from '../pages/student/CVEditorPage';
import CVPreviewPage from '../pages/student/CVPreviewPage';
import TasksPage from '../pages/student/TasksPage';
import SubjectsPage from '../pages/student/SubjectsPage';
import StudySessionsPage from '../pages/student/StudySessionsPage';
import StudyTimerPage from '../pages/student/StudyTimerPage';
import CalendarPage from '../pages/student/CalendarPage';
import GoalsPage from '../pages/student/GoalsPage';
import { AdminAnalyticsPage, AdminDataPage, AdminOverviewPage, AdminReportsPage, AdminSystemLogsPage } from '../pages/admin/AdminPages';

export const AppRoutes = () => {
  return (
    <Routes>
      {/* Root redirect */}
      <Route path="/" element={<Navigate to="/dashboard" replace />} />

      {/* Auth Routes */}
      <Route path="/login" element={<LoginPage />} />
      <Route path="/signup" element={<SignupPage />} />
      <Route path="/forgot-password" element={<ForgotPasswordPage />} />

      {/* Student Protected Layout */}
      <Route element={<AppLayout />}>
        <Route path="/dashboard" element={<DashboardPage />} />
        <Route path="/study-timer" element={<StudyTimerPage />} />
        <Route path="/tasks" element={<TasksPage />} />
        <Route path="/subjects" element={<SubjectsPage />} />
        <Route path="/study-sessions" element={<StudySessionsPage />} />
        <Route path="/calendar" element={<CalendarPage />} />
        <Route path="/goals" element={<GoalsPage />} />
        {/* Quiz Center Routes */}
        <Route path="/quiz" element={<QuizCenterPage />} />
        <Route path="/quiz/take/:id" element={<TakeQuizPage />} />
        <Route path="/quiz/results/:attemptId" element={<QuizResultsPage />} />
        <Route path="/quiz/history" element={<QuizHistoryPage />} />

        {/* CV Builder Routes */}
        <Route path="/cv-builder" element={<CVBuilderPage />} />
        <Route path="/cv-builder/new" element={<CVEditorPage />} />
        <Route path="/cv-builder/:id/edit" element={<CVEditorPage />} />
        <Route path="/cv-builder/:id/preview" element={<CVPreviewPage />} />

        <Route path="/analytics" element={<AnalyticsPage />} />
        <Route path="/reports" element={<ReportsPage />} />
        <Route path="/achievements" element={<AchievementsPage />} />
        <Route path="/profile" element={<StudentProfilePage />} />
        <Route path="/settings" element={<SettingsPage />} />
        <Route path="/feedback" element={<FeedbackPage />} />
      </Route>

      {/* Admin Portal Layout */}
      <Route path="/admin" element={<AdminLayout />}>
        <Route
          index
          element={<AdminOverviewPage />}
        />
        <Route
          path="users"
          element={<AdminDataPage section="users" />}
        />
        <Route
          path="study-sessions"
          element={<AdminDataPage section="study-sessions" />}
        />
        <Route
          path="tasks"
          element={<AdminDataPage section="tasks" />}
        />
        <Route
          path="subjects"
          element={<AdminDataPage section="subjects" />}
        />
        <Route
          path="goals"
          element={<AdminDataPage section="goals" />}
        />
        <Route
          path="reports"
          element={<AdminReportsPage />}
        />
        <Route
          path="analytics"
          element={<AdminAnalyticsPage />}
        />
        <Route path="feedback" element={<AdminFeedbackPage />} />
        <Route path="achievements" element={<AdminDataPage section="achievements" />} />
        <Route path="settings" element={<AdminDataPage section="settings" />} />
        <Route path="system-logs" element={<AdminSystemLogsPage />} />
        <Route path="support" element={<AdminFeedbackPage />} />
      </Route>

      {/* Fallback 404 Route */}
      <Route path="*" element={<Navigate to="/dashboard" replace />} />
    </Routes>
  );
};

export default AppRoutes;
