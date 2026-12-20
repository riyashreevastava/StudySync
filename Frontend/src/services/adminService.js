const call = async (path, options = {}) => {
  const token = localStorage.getItem('token');
  const response = await fetch(path, { ...options, headers: { ...(options.body ? { 'Content-Type': 'application/json' } : {}), ...(token ? { Authorization: `Bearer ${token}` } : {}), ...options.headers } });
  const body = await response.json().catch(() => ({}));
  if (!response.ok || body.success === false) throw new Error(body.message || `Request failed (${response.status}).`);
  return body.data;
};
export const getAdminData = (section) => call(`/api/admin/${section}`);
export const updateAdminRole = (id, role) => call(`/api/admin/users/${id}/role`, { method: 'PATCH', body: JSON.stringify({ role }) });
export const downloadAdminReport = async (type) => {
  const token = localStorage.getItem('token');
  const response = await fetch(`/api/admin/reports/export?type=${encodeURIComponent(type)}`, { headers: token ? { Authorization: `Bearer ${token}` } : {} });
  if (!response.ok) { const body = await response.json().catch(() => ({})); throw new Error(body.message || `Export failed (${response.status}).`); }
  return { blob: await response.blob(), name: response.headers.get('Content-Disposition')?.match(/filename="?([^";]+)"?/)?.[1] || 'studysync-admin-report.csv' };
};
