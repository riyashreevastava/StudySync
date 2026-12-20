const callApi = async (path, options = {}) => {
  const token = localStorage.getItem('token');
  const response = await fetch(path, {
    ...options,
    headers: {
      ...(options.body ? { 'Content-Type': 'application/json' } : {}),
      ...(token ? { Authorization: `Bearer ${token}` } : {}),
      ...options.headers,
    },
  });
  const body = await response.json().catch(() => ({}));
  if (!response.ok || body.success === false) throw new Error(body.message || `Request failed (${response.status}).`);
  return body.data;
};

const json = (method, value) => ({ method, body: JSON.stringify(value) });

export const getDashboard = () => callApi('/api/dashboard');
export const getTasks = () => callApi('/api/tasks');
export const createTask = (task) => callApi('/api/tasks', json('POST', task));
export const updateTask = (id, task) => callApi(`/api/tasks/${id}`, json('PUT', task));
export const updateTaskStatus = (id, status) => callApi(`/api/tasks/${id}/status`, json('PATCH', { status }));
export const deleteTask = (id) => callApi(`/api/tasks/${id}`, { method: 'DELETE' });

export const getSubjects = () => callApi('/api/subjects');
export const createSubject = (subject) => callApi('/api/subjects', json('POST', subject));
export const updateSubject = (id, subject) => callApi(`/api/subjects/${id}`, json('PUT', subject));
export const deleteSubject = (id) => callApi(`/api/subjects/${id}`, { method: 'DELETE' });

export const getSessions = () => callApi('/api/study-sessions');
export const startSession = (subjectId) => callApi('/api/study-sessions/start', json('POST', { subjectId: subjectId || null }));
export const pauseSession = (id) => callApi(`/api/study-sessions/${id}/pause`, { method: 'POST' });
export const resumeSession = (id) => callApi(`/api/study-sessions/${id}/resume`, { method: 'POST' });
export const stopSession = (id) => callApi(`/api/study-sessions/${id}/stop`, { method: 'POST' });

export const getGoals = () => callApi('/api/goals');
export const createGoal = (goal) => callApi('/api/goals', json('POST', goal));
export const updateGoal = (id, goal) => callApi(`/api/goals/${id}`, json('PUT', goal));
export const updateGoalProgress = (id, progress) => callApi(`/api/goals/${id}/progress?value=${progress}`, { method: 'PATCH' });
export const completeGoal = (id) => callApi(`/api/goals/${id}/complete`, { method: 'PATCH' });
export const deleteGoal = (id) => callApi(`/api/goals/${id}`, { method: 'DELETE' });
