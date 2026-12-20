const API_BASE = '/api/notifications';

const authHeaders = () => {
  const token = localStorage.getItem('token');
  return token ? { Authorization: `Bearer ${token}` } : {};
};

const request = async (path = '', options = {}) => {
  const response = await fetch(`${API_BASE}${path}`, {
    ...options,
    headers: { ...authHeaders(), ...options.headers },
  });
  const body = await response.json().catch(() => ({}));
  if (!response.ok || !body.success) {
    throw new Error(body.message || `Notification request failed (${response.status}).`);
  }
  return body.data;
};

export const getNotifications = () => request();
export const getUnreadNotificationCount = async () => {
  const data = await request('/unread-count');
  return data.unreadCount;
};
export const markNotificationRead = (id) => request(`/${id}/read`, { method: 'PATCH' });
export const markAllNotificationsRead = () => request('/read-all', { method: 'PATCH' });
