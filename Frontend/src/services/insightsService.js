const call = async (url, options = {}) => {
  const token = localStorage.getItem('token');
  const response = await fetch(url, { ...options, headers: { ...(options.body ? { 'Content-Type': 'application/json' } : {}), ...(token ? { Authorization: `Bearer ${token}` } : {}), ...options.headers } });
  if (!response.ok) { const body = await response.json().catch(() => ({})); throw new Error(body.message || `Request failed (${response.status}).`); }
  const body = await response.json(); if (body.success === false) throw new Error(body.message || 'Request failed.'); return body.data;
};
const json = (method, data) => ({ method, body: JSON.stringify(data) });
const query = (params) => { const q = new URLSearchParams(); Object.entries(params).forEach(([k,v]) => { if (v !== '' && v != null) q.set(k, v); }); return q.toString(); };
export const getAnalytics = (params) => call(`/api/analytics?${query(params)}`);
export const getReport = (params) => call(`/api/reports/data?${query(params)}`);
export const exportReport = async (params) => { const token=localStorage.getItem('token'); const res=await fetch(`/api/reports/export?${query(params)}`, {headers: token?{Authorization:`Bearer ${token}`}:{}}); if(!res.ok){const b=await res.json().catch(()=>({}));throw new Error(b.message||`Export failed (${res.status}).`);} return {blob:await res.blob(),name:res.headers.get('Content-Disposition')?.match(/filename="?([^";]+)"?/)?.[1]||'studysync-report.csv'}; };
export const getAchievements = () => call('/api/achievements');
export const getProfile = () => call('/api/profile');
export const saveProfile = (data) => call('/api/profile', json('PUT', data));
export const getSettings = () => call('/api/settings');
export const saveSettings = (data) => call('/api/settings', json('PUT', data));
export const getFeedback = () => call('/api/feedback');
export const submitFeedback = (data) => call('/api/feedback', json('POST', data));
export const getAdminFeedback = () => call('/api/feedback/admin');
export const updateAdminFeedback = (id, data) => call(`/api/feedback/admin/${id}`, { ...json('PATCH', data) });
