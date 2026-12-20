import React, { useEffect, useMemo, useState } from 'react';
import { CheckCircle2, Circle, Pencil, Plus, Search, Trash2 } from 'lucide-react';
import { Link } from 'react-router-dom';
import { Card } from '../../components/ui/Card';
import Button from '../../components/ui/Button';
import Input from '../../components/ui/Input';
import Badge from '../../components/ui/Badge';
import LoadingSpinner from '../../components/ui/LoadingSpinner';
import Modal from '../../components/ui/Modal';
import ConfirmDialog from '../../components/ui/ConfirmDialog';
import { useToast } from '../../context/ToastContext';
import { createTask, deleteTask, getSubjects, getTasks, updateTask, updateTaskStatus } from '../../services/academicService';

const blankTask = { title: '', description: '', dueDate: '', priority: 'MEDIUM', status: 'TODO', subjectId: '' };
const statusLabel = { TODO: 'To do', IN_PROGRESS: 'In progress', COMPLETED: 'Completed' };

export default function TasksPage() {
  const toast = useToast();
  const [tasks, setTasks] = useState([]);
  const [subjects, setSubjects] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [query, setQuery] = useState('');
  const [statusFilter, setStatusFilter] = useState('ALL');
  const [priorityFilter, setPriorityFilter] = useState('ALL');
  const [editorOpen, setEditorOpen] = useState(false);
  const [editing, setEditing] = useState(null);
  const [form, setForm] = useState(blankTask);
  const [saving, setSaving] = useState(false);
  const [deleteTarget, setDeleteTarget] = useState(null);

  const load = async () => {
    setLoading(true); setError('');
    try { const [taskList, subjectList] = await Promise.all([getTasks(), getSubjects()]); setTasks(taskList || []); setSubjects(subjectList || []); }
    catch (e) { setError(e.message || 'Could not load tasks.'); }
    finally { setLoading(false); }
  };
  useEffect(() => { load(); }, []);

  const visible = useMemo(() => tasks.filter((task) => {
    const matchesText = `${task.title} ${task.description || ''} ${task.subjectName || ''}`.toLowerCase().includes(query.toLowerCase());
    return matchesText && (statusFilter === 'ALL' || task.status === statusFilter) && (priorityFilter === 'ALL' || task.priority === priorityFilter);
  }), [tasks, query, statusFilter, priorityFilter]);

  const openEditor = (task = null) => {
    setEditing(task);
    setForm(task ? { title: task.title, description: task.description || '', dueDate: task.dueDate || '', priority: task.priority, status: task.status, subjectId: task.subjectId || '' } : blankTask);
    setEditorOpen(true);
  };
  const save = async (event) => {
    event.preventDefault();
    if (!form.title.trim()) return;
    setSaving(true);
    const payload = { ...form, title: form.title.trim(), subjectId: form.subjectId ? Number(form.subjectId) : null, dueDate: form.dueDate || null };
    try {
      const updated = editing ? await updateTask(editing.id, payload) : await createTask(payload);
      setTasks((items) => editing ? items.map((item) => item.id === updated.id ? updated : item) : [updated, ...items]);
      setEditorOpen(false); toast.success(editing ? 'Task updated.' : 'Task created.');
    } catch (e) { toast.error(e.message || 'Could not save task.'); }
    finally { setSaving(false); }
  };
  const changeStatus = async (task) => {
    const next = task.status === 'COMPLETED' ? 'TODO' : 'COMPLETED';
    setTasks((items) => items.map((item) => item.id === task.id ? { ...item, status: next } : item));
    try { const result = await updateTaskStatus(task.id, next); setTasks((items) => items.map((item) => item.id === task.id ? result : item)); }
    catch (e) { setTasks((items) => items.map((item) => item.id === task.id ? task : item)); toast.error(e.message || 'Could not update task status.'); }
  };
  const remove = async () => {
    try { await deleteTask(deleteTarget.id); setTasks((items) => items.filter((item) => item.id !== deleteTarget.id)); toast.success('Task deleted.'); }
    catch (e) { toast.error(e.message || 'Could not delete task.'); }
    finally { setDeleteTarget(null); }
  };

  return <div className="space-y-6">
    <div className="flex flex-col sm:flex-row sm:items-end justify-between gap-4"><div><p className="text-xs font-semibold uppercase tracking-wider text-primary-600">Stay on track</p><h2 className="mt-1 text-2xl font-extrabold text-navy-900">Tasks</h2><p className="mt-1 text-sm text-navy-500">Plan assignments, deadlines, and priorities.</p></div><Button icon={Plus} onClick={() => openEditor()}>Add task</Button></div>
    <Card className="p-4"><div className="grid gap-3 md:grid-cols-[1fr_180px_180px]"><Input aria-label="Search tasks" placeholder="Search tasks or subjects…" leftIcon={Search} value={query} onChange={(e) => setQuery(e.target.value)} /><select className="h-11 rounded-xl border border-navy-200 bg-white px-3 text-sm" value={statusFilter} onChange={(e) => setStatusFilter(e.target.value)} aria-label="Filter by status"><option value="ALL">All statuses</option><option value="TODO">To do</option><option value="IN_PROGRESS">In progress</option><option value="COMPLETED">Completed</option></select><select className="h-11 rounded-xl border border-navy-200 bg-white px-3 text-sm" value={priorityFilter} onChange={(e) => setPriorityFilter(e.target.value)} aria-label="Filter by priority"><option value="ALL">All priorities</option><option value="HIGH">High priority</option><option value="MEDIUM">Medium priority</option><option value="LOW">Low priority</option></select></div></Card>
    {loading ? <div className="py-16"><LoadingSpinner message="Loading your tasks…" /></div> : error ? <Card className="p-8 text-center"><p className="text-sm text-rose-600">{error}</p><Button className="mt-4" variant="outline" onClick={load}>Try again</Button></Card> : visible.length === 0 ? <Card className="p-10 text-center"><div className="mx-auto flex h-12 w-12 items-center justify-center rounded-2xl bg-primary-50 text-primary-600"><CheckCircle2 /></div><h3 className="mt-4 font-bold text-navy-900">{tasks.length ? 'No matching tasks' : 'No tasks yet'}</h3><p className="mt-1 text-sm text-navy-500">{tasks.length ? 'Try a different search or filter.' : 'Create a task to start organizing your work.'}</p>{!tasks.length && <Button className="mt-4" icon={Plus} onClick={() => openEditor()}>Create your first task</Button>}</Card> : <div className="space-y-3">{visible.map((task) => <Card key={task.id} className={`p-4 md:p-5 ${task.status === 'COMPLETED' ? 'opacity-75' : ''}`}><div className="flex items-start gap-3"><button type="button" onClick={() => changeStatus(task)} aria-label={task.status === 'COMPLETED' ? 'Reopen task' : 'Complete task'} className="mt-1 text-primary-600">{task.status === 'COMPLETED' ? <CheckCircle2 /> : <Circle />}</button><div className="min-w-0 flex-1"><div className="flex flex-wrap items-center gap-2"><h3 className={`font-bold text-navy-900 ${task.status === 'COMPLETED' ? 'line-through' : ''}`}>{task.title}</h3><Badge variant={task.priority === 'HIGH' ? 'danger' : task.priority === 'LOW' ? 'success' : 'warning'}>{task.priority}</Badge><Badge variant={task.status === 'COMPLETED' ? 'success' : 'primary'}>{statusLabel[task.status] || task.status}</Badge></div>{task.description && <p className="mt-1 text-sm text-navy-500">{task.description}</p>}<div className="mt-2 flex flex-wrap gap-x-4 gap-y-1 text-xs text-navy-500">{task.dueDate && <span>Due {new Date(`${task.dueDate}T00:00:00`).toLocaleDateString()}</span>}{task.subjectName && <Link className="text-primary-600 hover:underline" to="/subjects">{task.subjectName}</Link>}</div></div><div className="flex shrink-0 gap-1"><Button size="icon" variant="ghost" aria-label="Edit task" onClick={() => openEditor(task)}><Pencil className="h-4 w-4" /></Button><Button size="icon" variant="ghost" aria-label="Delete task" onClick={() => setDeleteTarget(task)}><Trash2 className="h-4 w-4 text-rose-500" /></Button></div></div></Card>)}</div>}
    <Modal isOpen={editorOpen} onClose={() => setEditorOpen(false)} title={editing ? 'Edit task' : 'Create task'} description="Add the details and deadline for this task."><form onSubmit={save} className="space-y-4"><Input label="Task title" required maxLength={180} value={form.title} onChange={(e) => setForm({ ...form, title: e.target.value })} placeholder="e.g. Biology lab report" /><label className="block text-xs font-semibold text-navy-700">Description<textarea className="mt-1.5 min-h-20 w-full rounded-xl border border-navy-200 p-3 text-sm" maxLength={2000} value={form.description} onChange={(e) => setForm({ ...form, description: e.target.value })} /></label><div className="grid gap-3 sm:grid-cols-2"><label className="text-xs font-semibold text-navy-700">Due date<input type="date" className="mt-1.5 h-11 w-full rounded-xl border border-navy-200 px-3 text-sm" value={form.dueDate} onChange={(e) => setForm({ ...form, dueDate: e.target.value })} /></label><label className="text-xs font-semibold text-navy-700">Subject<select className="mt-1.5 h-11 w-full rounded-xl border border-navy-200 px-3 text-sm" value={form.subjectId} onChange={(e) => setForm({ ...form, subjectId: e.target.value })}><option value="">No subject</option>{subjects.map((subject) => <option key={subject.id} value={subject.id}>{subject.name}</option>)}</select></label><label className="text-xs font-semibold text-navy-700">Priority<select className="mt-1.5 h-11 w-full rounded-xl border border-navy-200 px-3 text-sm" value={form.priority} onChange={(e) => setForm({ ...form, priority: e.target.value })}><option value="LOW">Low</option><option value="MEDIUM">Medium</option><option value="HIGH">High</option></select></label><label className="text-xs font-semibold text-navy-700">Status<select className="mt-1.5 h-11 w-full rounded-xl border border-navy-200 px-3 text-sm" value={form.status} onChange={(e) => setForm({ ...form, status: e.target.value })}><option value="TODO">To do</option><option value="IN_PROGRESS">In progress</option><option value="COMPLETED">Completed</option></select></label></div><div className="flex justify-end gap-2"><Button variant="outline" onClick={() => setEditorOpen(false)}>Cancel</Button><Button type="submit" isLoading={saving}>{editing ? 'Save changes' : 'Create task'}</Button></div></form></Modal>
    <ConfirmDialog isOpen={!!deleteTarget} onClose={() => setDeleteTarget(null)} onConfirm={remove} title="Delete task?" message={`“${deleteTarget?.title || ''}” will be permanently deleted.`} confirmText="Delete task" />
  </div>;
}
