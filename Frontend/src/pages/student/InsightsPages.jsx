import React, { useEffect, useMemo, useState } from 'react';
import { BarChart3, Trophy, UserRound, Settings2, MessageSquare, Download, RefreshCw } from 'lucide-react';
import { Card } from '../../components/ui/Card';
import Button from '../../components/ui/Button';
import Input from '../../components/ui/Input';
import LoadingSpinner from '../../components/ui/LoadingSpinner';
import { getSubjects } from '../../services/academicService';
import {
  exportReport,
  getAchievements,
  getAdminFeedback,
  getAnalytics,
  getFeedback,
  getProfile,
  getReport,
  getSettings,
  saveProfile,
  saveSettings,
  submitFeedback,
  updateAdminFeedback,
} from '../../services/insightsService';

const title = 'text-2xl font-extrabold text-navy-900';
const field = 'h-11 rounded-xl border border-navy-200 bg-white px-3 text-sm text-navy-800';

function Page({ name, subtitle, icon: Icon, children }) {
  return (
    <div className="space-y-6">
      <header className="flex items-center gap-3">
        <div className="rounded-2xl bg-primary-50 p-3 text-primary-600">
          <Icon className="h-6 w-6" />
        </div>
        <div>
          <h1 className={title}>{name}</h1>
          <p className="mt-1 text-sm text-navy-500">{subtitle}</p>
        </div>
      </header>
      {children}
    </div>
  );
}

function State({ loading, error, onRetry, empty, children }) {
  if (loading) {
    return (
      <div className="py-14">
        <LoadingSpinner message="Loading saved data…" />
      </div>
    );
  }
  if (error) {
    return (
      <Card className="p-6">
        <p className="text-sm text-rose-600">{error}</p>
        <Button className="mt-3" variant="outline" onClick={onRetry}>
          Try again
        </Button>
      </Card>
    );
  }
  if (empty) {
    return <Card className="p-8 text-center text-sm text-navy-500">{empty}</Card>;
  }
  return typeof children === 'function' ? children() : children;
}

function useLoad(loader, deps = []) {
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const reload = async () => {
    setLoading(true);
    setError('');
    try {
      setData(await loader());
    } catch (e) {
      setError(e.message || 'Could not load saved data.');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    reload();
  }, deps);

  return { data, setData, loading, error, reload };
}

function Metric({ label, value, hint }) {
  return (
    <Card className="p-5">
      <p className="text-sm text-navy-500">{label}</p>
      <p className="mt-2 text-2xl font-extrabold text-navy-900">{value}</p>
      {hint && <p className="mt-1 text-xs text-navy-400">{hint}</p>}
    </Card>
  );
}

const toDate = (date) => {
  const d = new Date(date);
  return new Date(d.getTime() - d.getTimezoneOffset() * 60000).toISOString().slice(0, 10);
};

export function AnalyticsPage() {
  const today = toDate(new Date());
  const [range, setRange] = useState(30);
  const [subjectId, setSubjectId] = useState('');
  const [dates, setDates] = useState({ from: '', to: '' });
  const [subjects, setSubjects] = useState([]);
  const [subjectError, setSubjectError] = useState('');

  useEffect(() => {
    getSubjects().then(setSubjects).catch((e) => setSubjectError(e.message));
  }, []);

  const params = useMemo(
    () => ({
      from:
        dates.from ||
        (() => {
          const d = new Date(`${today}T00:00:00`);
          d.setDate(d.getDate() - range + 1);
          return toDate(d);
        })(),
      to: dates.to || today,
      subjectId,
    }),
    [dates, range, today, subjectId]
  );

  const { data, loading, error, reload } = useLoad(
    () => getAnalytics(params),
    [params.from, params.to, params.subjectId]
  );

  const dailyList = data?.daily || [];
  const subjectList = data?.subjects || [];
  const maxDailyMinutes = Math.max(1, ...dailyList.map((x) => x.studyMinutes || 0));

  return (
    <Page name="Analytics" subtitle="Your study, task, goal, and quiz activity from saved records." icon={BarChart3}>
      <div className="flex flex-wrap gap-3">
        <select
          aria-label="Date range"
          className={field}
          value={range}
          onChange={(e) => {
            setDates({ from: '', to: '' });
            setRange(Number(e.target.value));
          }}
        >
          <option value={7}>Last 7 days</option>
          <option value={30}>Last 30 days</option>
          <option value={90}>Last 90 days</option>
          <option value={365}>Last 12 months</option>
        </select>
        <input
          aria-label="From date"
          type="date"
          className={field}
          value={dates.from}
          max={dates.to || today}
          onChange={(e) => setDates((d) => ({ ...d, from: e.target.value }))}
        />
        <input
          aria-label="To date"
          type="date"
          className={field}
          value={dates.to}
          max={today}
          onChange={(e) => setDates((d) => ({ ...d, to: e.target.value }))}
        />
        <select
          aria-label="Subject filter"
          className={field}
          value={subjectId}
          onChange={(e) => setSubjectId(e.target.value)}
        >
          <option value="">All subjects</option>
          {subjects.map((s) => (
            <option key={s.id} value={s.id}>
              {s.name}
            </option>
          ))}
        </select>
        <Button variant="outline" icon={RefreshCw} onClick={reload}>
          Refresh
        </Button>
      </div>
      {subjectError && <p className="text-xs text-rose-600">Subject filter unavailable: {subjectError}</p>}
      <State loading={loading} error={error} onRetry={reload}>
        {data && (
          <>
            <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
              <Metric
                label="Study time"
                value={`${data.studyMinutes ?? 0} min`}
                hint={`${data.sessionCount ?? 0} completed sessions`}
              />
              <Metric
                label="Tasks completed"
                value={`${data.tasksCompleted ?? 0} / ${data.tasksCreated ?? 0}`}
              />
              <Metric
                label="Goals completed"
                value={`${data.goalsCompleted ?? 0} / ${data.goalCount ?? 0}`}
              />
              <Metric
                label="Quiz performance"
                value={`${data.quizAverageScore ?? 0}%`}
                hint={`${data.quizAttempts ?? 0} attempts · best ${data.quizBestScore ?? 0}%`}
              />
            </div>
            <div className="grid gap-5 lg:grid-cols-2">
              <Card className="p-5">
                <h2 className="font-bold text-navy-900">Daily activity</h2>
                {dailyList.length === 0 ? (
                  <p className="mt-5 text-sm text-navy-500">No activity recorded in this period.</p>
                ) : (
                  <div className="mt-5 flex h-52 items-end gap-1 overflow-x-auto border-b border-navy-100 pb-1">
                    {dailyList.map((d) => (
                      <div
                        key={d.date}
                        title={`${d.date}: ${d.studyMinutes ?? 0} study minutes`}
                        className="flex min-w-3 flex-1 flex-col items-center justify-end"
                      >
                        <div
                          className="w-full max-w-7 rounded-t bg-gradient-to-t from-primary-600 to-secondary-400"
                          style={{
                            height: `${Math.max(
                              3,
                              Math.min(100, ((d.studyMinutes ?? 0) / maxDailyMinutes) * 100)
                            )}%`,
                          }}
                        />
                        <span className="mt-1 text-[9px] text-navy-400">{d.date.slice(8)}</span>
                      </div>
                    ))}
                  </div>
                )}
                <p className="mt-2 text-xs text-navy-400">Minutes studied per day</p>
              </Card>
              <Card className="p-5">
                <h2 className="font-bold text-navy-900">By subject</h2>
                {subjectList.length === 0 ? (
                  <p className="mt-5 text-sm text-navy-500">No subjects or activity to show.</p>
                ) : (
                  <div className="mt-4 space-y-4">
                    {subjectList.map((s) => (
                      <div key={s.subjectId}>
                        <div className="flex justify-between gap-3 text-sm">
                          <span className="truncate font-medium text-navy-700">{s.subjectName}</span>
                          <span className="text-navy-500">
                            {s.studyMinutes ?? 0} min · {s.tasksCompleted ?? 0} tasks
                          </span>
                        </div>
                        <div className="mt-1 h-2 rounded-full bg-navy-100">
                          <div
                            className="h-2 rounded-full bg-secondary-500"
                            style={{
                              width: `${Math.max(
                                2,
                                Math.min(100, ((s.studyMinutes ?? 0) / Math.max(1, s.studyMinutes ?? 0)) * 100)
                              )}%`,
                            }}
                          />
                        </div>
                        <p className="mt-1 text-xs text-navy-400">
                          {s.sessions ?? 0} sessions · {s.quizAttempts ?? 0} quizzes · avg {s.quizAverageScore ?? 0}%
                        </p>
                      </div>
                    ))}
                  </div>
                )}
              </Card>
            </div>
            <Card className="p-4 text-sm text-navy-600">
              Today: {data.todayStudyMinutes ?? 0} of {data.dailyStudyGoalMinutes ?? 0} study minutes
            </Card>
          </>
        )}
      </State>
    </Page>
  );
}

export function ReportsPage() {
  const today = toDate(new Date());
  const [filters, setFilters] = useState({
    type: 'SUMMARY',
    from: toDate(new Date(Date.now() - 29 * 86400000)),
    to: today,
    subjectId: '',
  });
  const { data, loading, error, reload } = useLoad(
    () => getReport(filters),
    [filters.type, filters.from, filters.to, filters.subjectId]
  );
  const [busy, setBusy] = useState(false);
  const [message, setMessage] = useState('');
  const [subjects, setSubjects] = useState([]);

  useEffect(() => {
    getSubjects().then(setSubjects).catch((e) => setMessage(`Subject filter unavailable: ${e.message}`));
  }, []);

  const download = async () => {
    setBusy(true);
    setMessage('');
    try {
      const file = await exportReport(filters);
      const url = URL.createObjectURL(file.blob);
      const a = document.createElement('a');
      a.href = url;
      a.download = file.name;
      document.body.appendChild(a);
      a.click();
      a.remove();
      URL.revokeObjectURL(url);
      setMessage('Report downloaded.');
    } catch (e) {
      setMessage(e.message || 'Could not export report.');
    } finally {
      setBusy(false);
    }
  };

  const rows = data?.rows || [];

  return (
    <Page name="Reports" subtitle="Generate and download reports from your stored StudySync activity." icon={BarChart3}>
      <div className="flex flex-wrap gap-3">
        <select
          className={field}
          value={filters.type}
          onChange={(e) => setFilters((f) => ({ ...f, type: e.target.value }))}
        >
          <option value="SUMMARY">Summary</option>
          <option value="TASKS">Tasks</option>
          <option value="SESSIONS">Study sessions</option>
          <option value="GOALS">Goals</option>
          <option value="QUIZZES">Quiz attempts</option>
        </select>
        <input
          aria-label="From date"
          type="date"
          className={field}
          value={filters.from}
          onChange={(e) => setFilters((f) => ({ ...f, from: e.target.value }))}
        />
        <input
          aria-label="To date"
          type="date"
          className={field}
          value={filters.to}
          onChange={(e) => setFilters((f) => ({ ...f, to: e.target.value }))}
        />
        <select
          className={field}
          value={filters.subjectId}
          onChange={(e) => setFilters((f) => ({ ...f, subjectId: e.target.value }))}
        >
          <option value="">All subjects</option>
          {subjects.map((s) => (
            <option key={s.id} value={s.id}>
              {s.name}
            </option>
          ))}
        </select>
        <Button icon={Download} isLoading={busy} onClick={download}>
          Download CSV
        </Button>
      </div>
      {message && <p role="status" className="text-sm text-primary-700">{message}</p>}
      <State loading={loading} error={error} onRetry={reload}>
        {data && (
          <Card className="overflow-x-auto p-5">
            <div className="mb-4 flex flex-wrap justify-between gap-2">
              <h2 className="font-bold text-navy-900">{data.type} report</h2>
              <p className="text-sm text-navy-500">
                {data.from} – {data.to}
              </p>
            </div>
            <dl className="mb-5 grid gap-3 sm:grid-cols-2 lg:grid-cols-4">
              {Object.entries(data.summary || {}).map(([k, v]) => (
                <div key={k} className="rounded-xl bg-navy-50 p-3">
                  <dt className="text-xs text-navy-500">{k}</dt>
                  <dd className="mt-1 font-bold text-navy-900">{v}</dd>
                </div>
              ))}
            </dl>
            {rows.length === 0 ? (
              <p className="py-8 text-center text-sm text-navy-500">No saved records match this report.</p>
            ) : (
              <table className="w-full min-w-[600px] text-left text-sm">
                <thead>
                  <tr>
                    {Object.keys(rows[0] || {}).map((k) => (
                      <th key={k} className="border-b px-3 py-2 font-semibold text-navy-600">
                        {k}
                      </th>
                    ))}
                  </tr>
                </thead>
                <tbody>
                  {rows.map((r, i) => (
                    <tr key={i}>
                      {Object.values(r).map((v, j) => (
                        <td key={j} className="border-b border-navy-50 px-3 py-2 text-navy-700">
                          {String(v ?? '')}
                        </td>
                      ))}
                    </tr>
                  ))}
                </tbody>
              </table>
            )}
          </Card>
        )}
      </State>
    </Page>
  );
}

export function AchievementsPage() {
  const { data, loading, error, reload } = useLoad(getAchievements, []);
  const list = data || [];

  return (
    <Page name="Achievements" subtitle="Awards unlock from completed sessions, tasks, goals, and quiz results." icon={Trophy}>
      <State
        loading={loading}
        error={error}
        onRetry={reload}
        empty={data && list.length === 0 ? 'No achievement rules are available yet.' : null}
      >
        {data && (
          <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-3">
            {list.map((a) => (
              <Card
                key={a.code}
                className={`p-5 ${a.earned ? 'border-secondary-200 bg-secondary-50/40' : 'opacity-80'}`}
              >
                <div className="flex items-center justify-between">
                  <Trophy className={`h-6 w-6 ${a.earned ? 'text-secondary-600' : 'text-navy-300'}`} />
                  <span className="text-xs font-semibold text-navy-500">{a.earned ? 'Earned' : 'In progress'}</span>
                </div>
                <h2 className="mt-4 font-bold text-navy-900">{a.title}</h2>
                <p className="mt-1 text-sm text-navy-500">{a.description}</p>
                <div className="mt-4 h-2 rounded-full bg-navy-100">
                  <div
                    className="h-2 rounded-full bg-secondary-500"
                    style={{ width: `${Math.min(100, ((a.progress || 0) / (a.target || 1)) * 100)}%` }}
                  />
                </div>
                <p className="mt-2 text-xs text-navy-500">
                  {a.progress} / {a.target}
                  {a.unlockedAt ? ` · unlocked ${new Date(a.unlockedAt).toLocaleDateString()}` : ''}
                </p>
              </Card>
            ))}
          </div>
        )}
      </State>
    </Page>
  );
}

export function ProfilePage() {
  const { data, loading, error, reload } = useLoad(getProfile, []);
  const [name, setName] = useState('');
  const [busy, setBusy] = useState(false);
  const [notice, setNotice] = useState('');

  useEffect(() => {
    if (data) setName(data.fullName || '');
  }, [data]);

  const save = async (e) => {
    e.preventDefault();
    setNotice('');
    setBusy(true);
    try {
      const saved = await saveProfile({ fullName: name.trim() });
      setName(saved.fullName);
      setNotice('Profile saved successfully.');
      localStorage.setItem('userName', saved.fullName);
    } catch (err) {
      setNotice(err.message || 'Could not save profile.');
    } finally {
      setBusy(false);
    }
  };

  return (
    <Page name="Profile" subtitle="View and update the authenticated account profile." icon={UserRound}>
      <State loading={loading} error={error} onRetry={reload}>
        {data && (
          <Card className="max-w-2xl p-6">
            <form onSubmit={save} className="space-y-4">
              <Input
                label="Full name"
                required
                minLength={2}
                maxLength={100}
                value={name}
                onChange={(e) => setName(e.target.value)}
              />
              <Input label="Email address" type="email" value={data.email || ''} disabled readOnly />
              <p className="text-xs text-navy-500">Email is linked to your account and cannot be changed here.</p>
              <div>
                <Button isLoading={busy} type="submit">
                  Save profile
                </Button>
              </div>
              {notice && <p role="status" className="text-sm text-primary-700">{notice}</p>}
            </form>
          </Card>
        )}
      </State>
    </Page>
  );
}

export function SettingsPage() {
  const { data, loading, error, reload } = useLoad(getSettings, []);
  const [form, setForm] = useState(null);
  const [busy, setBusy] = useState(false);
  const [notice, setNotice] = useState('');

  useEffect(() => {
    if (data) {
      setForm({
        dailyStudyGoalMinutes: data.dailyStudyGoalMinutes ?? 120,
        weekStartsOn: data.weekStartsOn ?? 'MONDAY',
      });
    }
  }, [data]);

  const save = async (e) => {
    e.preventDefault();
    setBusy(true);
    setNotice('');
    try {
      const updated = await saveSettings({
        ...form,
        dailyStudyGoalMinutes: Number(form.dailyStudyGoalMinutes),
      });
      setForm(updated);
      setNotice('Preferences saved.');
    } catch (err) {
      setNotice(err.message || 'Could not save settings.');
    } finally {
      setBusy(false);
    }
  };

  return (
    <Page name="Settings" subtitle="Set your personal study target and calendar week start." icon={Settings2}>
      <State loading={loading} error={error} onRetry={reload}>
        {form && (
          <Card className="max-w-2xl p-6">
            <form onSubmit={save} className="space-y-5">
              <label className="block text-sm font-semibold text-navy-800">
                Daily study goal (minutes)
                <input
                  type="number"
                  required
                  min="15"
                  max="720"
                  className={`${field} mt-2 block w-full`}
                  value={form.dailyStudyGoalMinutes}
                  onChange={(e) => setForm({ ...form, dailyStudyGoalMinutes: e.target.value })}
                />
                <span className="mt-1 block text-xs font-normal text-navy-500">Choose between 15 and 720 minutes.</span>
              </label>
              <label className="block text-sm font-semibold text-navy-800">
                Week starts on
                <select
                  className={`${field} mt-2 block w-full`}
                  value={form.weekStartsOn}
                  onChange={(e) => setForm({ ...form, weekStartsOn: e.target.value })}
                >
                  <option value="MONDAY">Monday</option>
                  <option value="SUNDAY">Sunday</option>
                </select>
              </label>
              <Button type="submit" isLoading={busy}>
                Save settings
              </Button>
              {notice && <p role="status" className="text-sm text-primary-700">{notice}</p>}
            </form>
          </Card>
        )}
      </State>
    </Page>
  );
}

export function FeedbackPage() {
  const { data, loading, error, reload } = useLoad(getFeedback, []);
  const [form, setForm] = useState({ category: 'GENERAL', subject: '', message: '' });
  const [busy, setBusy] = useState(false);
  const [notice, setNotice] = useState('');

  const submit = async (e) => {
    e.preventDefault();
    setBusy(true);
    setNotice('');
    try {
      await submitFeedback(form);
      setForm({ category: 'GENERAL', subject: '', message: '' });
      setNotice('Feedback submitted successfully.');
      reload();
    } catch (err) {
      setNotice(err.message || 'Could not submit feedback.');
    } finally {
      setBusy(false);
    }
  };

  const list = data || [];

  return (
    <Page name="Feedback" subtitle="Send feedback to the StudySync team and track its status." icon={MessageSquare}>
      <Card className="max-w-2xl p-6">
        <form className="space-y-4" onSubmit={submit}>
          <label className="block text-sm font-semibold text-navy-700">
            Type
            <select
              className={`${field} mt-1 block w-full`}
              value={form.category}
              onChange={(e) => setForm({ ...form, category: e.target.value })}
            >
              <option value="GENERAL">General</option>
              <option value="BUG">Bug report</option>
              <option value="FEATURE">Feature request</option>
            </select>
          </label>
          <Input
            label="Subject"
            required
            maxLength={160}
            value={form.subject}
            onChange={(e) => setForm({ ...form, subject: e.target.value })}
          />
          <label className="block text-sm font-semibold text-navy-700">
            Details
            <textarea
              required
              maxLength={4000}
              rows={5}
              className="mt-1 block w-full rounded-xl border border-navy-200 p-3 text-sm"
              value={form.message}
              onChange={(e) => setForm({ ...form, message: e.target.value })}
            />
          </label>
          <Button type="submit" isLoading={busy}>
            Submit feedback
          </Button>
          {notice && <p role="status" className="text-sm text-primary-700">{notice}</p>}
        </form>
      </Card>
      <h2 className="font-bold text-navy-900">Your submissions</h2>
      <State
        loading={loading}
        error={error}
        onRetry={reload}
        empty={data && list.length === 0 ? 'No feedback submissions yet.' : null}
      >
        {data && (
          <div className="space-y-3">
            {list.map((f) => (
              <Card key={f.id} className="p-4">
                <div className="flex flex-wrap justify-between gap-2">
                  <h3 className="font-semibold text-navy-900">{f.subject}</h3>
                  <span className="rounded-full bg-navy-50 px-3 py-1 text-xs font-semibold">
                    {f.status?.replace('_', ' ')}
                  </span>
                </div>
                <p className="mt-1 text-sm text-navy-600">{f.message}</p>
                {f.adminResponse && (
                  <p className="mt-2 rounded-lg bg-primary-50 p-3 text-sm text-primary-800">
                    Response: {f.adminResponse}
                  </p>
                )}
                <p className="mt-2 text-xs text-navy-400">{new Date(f.createdAt).toLocaleString()}</p>
              </Card>
            ))}
          </div>
        )}
      </State>
    </Page>
  );
}

export function AdminFeedbackPage() {
  const { data, loading, error, reload } = useLoad(getAdminFeedback, []);
  const [busyId, setBusyId] = useState(null);
  const [notice, setNotice] = useState('');

  const update = async (item, status) => {
    setBusyId(item.id);
    setNotice('');
    try {
      const saved = await updateAdminFeedback(item.id, {
        status,
        adminResponse: item.adminResponse || '',
      });
      reload();
      setNotice(`Updated ${saved.subject}.`);
    } catch (e) {
      setNotice(e.message || 'Could not update feedback.');
    } finally {
      setBusyId(null);
    }
  };

  const list = data || [];

  return (
    <Page
      name="Feedback review"
      subtitle="Review submissions and update their status. Administrator access is enforced by the server."
      icon={MessageSquare}
    >
      {notice && <p role="status" className="text-sm text-primary-700">{notice}</p>}
      <State
        loading={loading}
        error={error}
        onRetry={reload}
        empty={data && list.length === 0 ? 'No feedback submissions.' : null}
      >
        {data && (
          <div className="space-y-4">
            {list.map((f) => (
              <Card key={f.id} className="space-y-3 p-5">
                <div className="flex flex-wrap justify-between gap-2">
                  <div>
                    <h2 className="font-bold text-navy-900">{f.subject}</h2>
                    <p className="text-xs text-navy-500">
                      {f.category} · {f.submitterName} ({f.submitterEmail}) · {new Date(f.createdAt).toLocaleString()}
                    </p>
                  </div>
                  <span className="rounded-full bg-primary-50 px-3 py-1 text-xs font-semibold text-primary-700">
                    {f.status}
                  </span>
                </div>
                <p className="whitespace-pre-wrap text-sm text-navy-700">{f.message}</p>
                <textarea
                  aria-label={`Response to ${f.subject}`}
                  defaultValue={f.adminResponse || ''}
                  onChange={(e) => {
                    f.adminResponse = e.target.value;
                  }}
                  className="w-full rounded-xl border border-navy-200 p-3 text-sm"
                  rows={2}
                  placeholder="Optional response to the student"
                />
                <div className="flex flex-wrap gap-2">
                  {['OPEN', 'IN_REVIEW', 'RESOLVED', 'CLOSED'].map((s) => (
                    <Button
                      key={s}
                      size="sm"
                      variant="outline"
                      disabled={busyId === f.id}
                      onClick={() => update(f, s)}
                    >
                      {busyId === f.id ? 'Saving…' : s.replace('_', ' ')}
                    </Button>
                  ))}
                </div>
              </Card>
            ))}
          </div>
        )}
      </State>
    </Page>
  );
}
