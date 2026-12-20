import React, { useEffect, useMemo, useState } from 'react';
import { Link } from 'react-router-dom';
import { Clock, Play } from 'lucide-react';
import { Card } from '../../components/ui/Card';
import Button from '../../components/ui/Button';
import Badge from '../../components/ui/Badge';
import LoadingSpinner from '../../components/ui/LoadingSpinner';
import { getSessions } from '../../services/academicService';

const duration = (seconds) => { const s = Math.max(0, Math.floor(seconds || 0)); const h = Math.floor(s / 3600); const m = Math.floor((s % 3600) / 60); return h ? `${h}h ${m}m` : `${m}m`; };
export default function StudySessionsPage() {
  const [sessions, setSessions] = useState([]); const [loading, setLoading] = useState(true); const [error, setError] = useState('');
  const load = async () => { setLoading(true); setError(''); try { setSessions(await getSessions() || []); } catch (e) { setError(e.message || 'Could not load study sessions.'); } finally { setLoading(false); } };
  useEffect(() => { load(); }, []);
  const totalSeconds = useMemo(() => sessions.filter((s) => s.status === 'COMPLETED').reduce((sum, s) => sum + (s.durationSeconds || 0), 0), [sessions]);
  return <div className="space-y-6"><div className="flex flex-col sm:flex-row sm:items-end justify-between gap-4"><div><p className="text-xs font-semibold uppercase tracking-wider text-primary-600">Your focus history</p><h2 className="mt-1 text-2xl font-extrabold text-navy-900">Study Sessions</h2><p className="mt-1 text-sm text-navy-500">{sessions.filter((s) => s.status === 'COMPLETED').length} completed sessions · {duration(totalSeconds)} total</p></div><Link to="/study-timer"><Button icon={Play}>Start timer</Button></Link></div>{loading ? <div className="py-16"><LoadingSpinner message="Loading your study history…" /></div> : error ? <Card className="p-8 text-center"><p className="text-sm text-rose-600">{error}</p><Button className="mt-4" variant="outline" onClick={load}>Try again</Button></Card> : sessions.length === 0 ? <Card className="p-10 text-center"><Clock className="mx-auto h-10 w-10 text-primary-500" /><h3 className="mt-4 font-bold text-navy-900">No sessions recorded</h3><p className="mt-1 text-sm text-navy-500">Start the study timer to record your first session.</p><Link to="/study-timer"><Button className="mt-4" icon={Play}>Start studying</Button></Link></Card> : <Card className="overflow-hidden"><div className="divide-y divide-navy-100">{sessions.map((s) => <div key={s.id} className="flex flex-col gap-2 p-4 sm:flex-row sm:items-center sm:justify-between"><div><div className="flex items-center gap-2"><h3 className="font-semibold text-navy-900">{s.subjectName || 'Independent study'}</h3><Badge variant={s.status === 'COMPLETED' ? 'success' : 'warning'}>{s.status.replace('_', ' ')}</Badge></div><p className="mt-1 text-xs text-navy-500">{new Date(s.startedAt).toLocaleString()}{s.endedAt ? ` · Finished ${new Date(s.endedAt).toLocaleTimeString([], { hour: 'numeric', minute: '2-digit' })}` : ''}</p></div><p className="font-mono text-sm font-bold text-navy-800">{duration(s.durationSeconds)}</p></div>)}</div></Card>}</div>;
}
