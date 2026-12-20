/** Quiz API client. Quiz records, attempts, scoring and results are server-authoritative. */
const API_BASE = '/api/quizzes';

const authHeaders = () => {
  const token = localStorage.getItem('token') || localStorage.getItem('studysync_auth_token');
  return { ...(token ? { Authorization: `Bearer ${token}` } : {}) };
};

const request = async (path, options = {}) => {
  const headers = { ...authHeaders(), ...(options.body ? { 'Content-Type': 'application/json' } : {}), ...options.headers };
  const response = await fetch(`${API_BASE}${path}`, { ...options, headers });
  const body = await response.json().catch(() => ({}));
  if (!response.ok || body.success === false) throw new Error(body.message || `Quiz request failed (${response.status}).`);
  return body.data;
};
const json = (method, value) => ({ method, body: JSON.stringify(value) });

export const getQuizzes = (filters = {}) => {
  const params = new URLSearchParams();
  if (filters.subject && filters.subject !== 'All') params.set('subject', filters.subject);
  if (filters.difficulty && filters.difficulty !== 'All') params.set('difficulty', filters.difficulty);
  if (filters.search) params.set('search', filters.search);
  const query = params.toString();
  return request(query ? `?${query}` : '');
};
export const getQuizById = (id) => request(`/${encodeURIComponent(id)}`);
export const startQuiz = (quizId) => request(`/${encodeURIComponent(quizId)}/start`, { method: 'POST' });
export const saveDraftAnswer = ({ attemptId, questionId, selectedOptionId, markedForReview }) => {
  if (!attemptId || !questionId) return Promise.reject(new Error('Quiz attempt or question is missing.'));
  return request(`/attempts/${encodeURIComponent(attemptId)}/save-answer`, json('POST', {
    questionId, selectedOptionId: selectedOptionId ?? null, markedForReview: Boolean(markedForReview),
  }));
};
export const submitQuiz = ({ attemptId, answers, markedForReview = [], timeSpentSeconds = 0 }) => {
  if (!attemptId) return Promise.reject(new Error('Quiz attempt is missing.'));
  return request(`/attempts/${encodeURIComponent(attemptId)}/submit`, json('POST', { answers, markedForReview, timeSpentSeconds }));
};
export const getAttemptResults = (attemptId) => request(`/attempts/${encodeURIComponent(attemptId)}/results`);
export const getAttempts = () => request('/history');
export const getQuizSummaryStats = () => request('/stats');
export const getAttemptById = getAttemptResults;
export const saveAttempt = submitQuiz;

export default { getQuizzes, getQuizById, startQuiz, saveDraftAnswer, submitQuiz, getAttemptResults, getAttempts, getAttemptById, saveAttempt, getQuizSummaryStats };
