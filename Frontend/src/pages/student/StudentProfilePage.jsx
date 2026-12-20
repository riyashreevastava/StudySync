import React, { useState, useEffect, useCallback } from 'react';
import {
  User, GraduationCap, Code2, Briefcase, Award, Link,
  FolderGit2, ChevronDown, ChevronUp, Plus, Trash2, Save,
  RefreshCw, CheckCircle2, AlertCircle, Edit3,
} from 'lucide-react';
import { Card } from '../../components/ui/Card';
import Button from '../../components/ui/Button';
import Input from '../../components/ui/Input';
import LoadingSpinner from '../../components/ui/LoadingSpinner';
import { getProfile, saveProfile } from '../../services/insightsService';
import { useToast } from '../../context/ToastContext';

// ─────────────────────────── helpers ────────────────────────────

const TABS = [
  { id: 'personal',        label: 'Personal Info',    icon: User },
  { id: 'education',       label: 'Education',         icon: GraduationCap },
  { id: 'skills',          label: 'Skills',            icon: Code2 },
  { id: 'projects',        label: 'Projects',          icon: FolderGit2 },
  { id: 'experience',      label: 'Experience',        icon: Briefcase },
  { id: 'certifications',  label: 'Certifications',    icon: Award },
  { id: 'achievements',    label: 'Achievements',      icon: CheckCircle2 },
  { id: 'links',           label: 'Links',             icon: Link },
];

const EMPTY_EDUCATION = {
  institution: '', degree: '', branch: '', currentYearSemester: '',
  startYear: '', graduationYear: '', gpa: '', relevantCoursework: '',
};
const EMPTY_PROJECT = {
  title: '', description: '', problemStatement: '', technologies: '',
  role: '', githubUrl: '', liveDemoUrl: '', startDate: '', endDate: '', keyContributions: '',
};
const EMPTY_EXPERIENCE = {
  organization: '', role: '', duration: '', responsibilities: '', keyContributions: '',
};
const EMPTY_CERTIFICATION = {
  name: '', issuingOrganization: '', issueDate: '', credentialId: '', credentialUrl: '',
};
const EMPTY_ACHIEVEMENT = {
  type: '', title: '', description: '', date: '',
};

function calcCompletion(profile) {
  if (!profile) return 0;
  let filled = 0;
  if (profile.fullName || profile.headline || profile.phone || profile.city || profile.careerObjective) filled++;
  if ((profile.education || []).length > 0) filled++;
  const s = profile.technicalSkills || {};
  const hasSkills = [...(s.languages||[]), ...(s.frameworks||[]), ...(s.databases||[]),
    ...(s.developerTools||[]), ...(s.other||[]), ...(profile.softSkills||[])].length > 0;
  if (hasSkills) filled++;
  if ((profile.projects || []).length > 0) filled++;
  if ((profile.experience || []).length > 0) filled++;
  if ((profile.certifications || []).length > 0) filled++;
  if ((profile.achievements || []).length > 0) filled++;
  if (profile.linkedin || profile.github || profile.portfolio) filled++;
  return Math.round((filled / 8) * 100);
}

function uid() {
  return '_' + Math.random().toString(36).slice(2, 9);
}

// ─────────────────────── small shared UI ────────────────────────

function SectionHeader({ icon: Icon, title, subtitle }) {
  return (
    <div className="flex items-start gap-3 mb-6">
      <div className="flex-shrink-0 w-10 h-10 rounded-xl bg-primary-50 flex items-center justify-center">
        <Icon className="w-5 h-5 text-primary-600" />
      </div>
      <div>
        <h2 className="text-lg font-semibold text-navy-900">{title}</h2>
        {subtitle && <p className="text-sm text-navy-500 mt-0.5">{subtitle}</p>}
      </div>
    </div>
  );
}

function FieldRow({ label, children, required }) {
  return (
    <div className="flex flex-col gap-1">
      <label className="text-sm font-medium text-navy-700">
        {label}{required && <span className="text-rose-500 ml-0.5">*</span>}
      </label>
      {children}
    </div>
  );
}

function Textarea({ value, onChange, placeholder, rows = 3, className = '' }) {
  return (
    <textarea
      value={value}
      onChange={onChange}
      placeholder={placeholder}
      rows={rows}
      className={`w-full px-3 py-2 rounded-xl border border-navy-200 bg-white text-navy-900 text-sm
        placeholder:text-navy-400 focus:outline-none focus:ring-2 focus:ring-primary-500 focus:border-transparent
        resize-none transition ${className}`}
    />
  );
}

function TagInput({ values, onChange, placeholder }) {
  const [input, setInput] = useState('');
  const add = () => {
    const v = input.trim();
    if (v && !values.includes(v)) onChange([...values, v]);
    setInput('');
  };
  const remove = (idx) => onChange(values.filter((_, i) => i !== idx));
  return (
    <div>
      <div className="flex gap-2 mb-2">
        <input
          className="flex-1 px-3 py-2 rounded-xl border border-navy-200 bg-white text-navy-900 text-sm
            placeholder:text-navy-400 focus:outline-none focus:ring-2 focus:ring-primary-500 focus:border-transparent transition"
          value={input}
          onChange={e => setInput(e.target.value)}
          placeholder={placeholder}
          onKeyDown={e => { if (e.key === 'Enter') { e.preventDefault(); add(); } }}
        />
        <Button variant="outline" size="sm" onClick={add} type="button">
          <Plus className="w-4 h-4" /> Add
        </Button>
      </div>
      {values.length > 0 && (
        <div className="flex flex-wrap gap-2">
          {values.map((v, i) => (
            <span key={i} className="inline-flex items-center gap-1 px-3 py-1 rounded-full bg-primary-50 text-primary-700 text-xs font-medium border border-primary-100">
              {v}
              <button type="button" onClick={() => remove(i)} className="ml-1 hover:text-rose-500 transition-colors">
                ×
              </button>
            </span>
          ))}
        </div>
      )}
    </div>
  );
}

function CollapsibleCard({ title, subtitle, onDelete, defaultOpen = false, children }) {
  const [open, setOpen] = useState(defaultOpen);
  return (
    <div className="border border-navy-200 rounded-2xl overflow-hidden bg-white shadow-sm">
      <div
        className="flex items-center justify-between px-4 py-3 cursor-pointer hover:bg-navy-50 transition-colors"
        onClick={() => setOpen(o => !o)}
      >
        <div>
          <p className="text-sm font-semibold text-navy-900">{title || <span className="text-navy-400 italic">Untitled</span>}</p>
          {subtitle && <p className="text-xs text-navy-500 mt-0.5">{subtitle}</p>}
        </div>
        <div className="flex items-center gap-2">
          {onDelete && (
            <button
              type="button"
              onClick={e => { e.stopPropagation(); onDelete(); }}
              className="p-1.5 rounded-lg text-navy-400 hover:text-rose-500 hover:bg-rose-50 transition-colors"
              title="Delete"
            >
              <Trash2 className="w-4 h-4" />
            </button>
          )}
          {open ? <ChevronUp className="w-4 h-4 text-navy-400" /> : <ChevronDown className="w-4 h-4 text-navy-400" />}
        </div>
      </div>
      {open && <div className="px-4 pb-4 pt-2 border-t border-navy-100">{children}</div>}
    </div>
  );
}

// ─────────────────────────── tabs ───────────────────────────────

function PersonalTab({ profile, onChange }) {
  const set = (k, v) => onChange({ ...profile, [k]: v });
  return (
    <div className="space-y-5">
      <SectionHeader icon={User} title="Personal Information" subtitle="Your basic profile details" />
      <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
        <FieldRow label="Full Name" required>
          <Input value={profile.fullName || ''} onChange={e => set('fullName', e.target.value)} placeholder="e.g. Riya Sharma" />
        </FieldRow>
        <FieldRow label="Email">
          <Input value={profile.email || ''} disabled className="bg-navy-50 cursor-not-allowed" />
        </FieldRow>
        <FieldRow label="Headline">
          <Input value={profile.headline || ''} onChange={e => set('headline', e.target.value)} placeholder="e.g. Full-Stack Developer | B.Tech CSE" />
        </FieldRow>
        <FieldRow label="Phone">
          <Input value={profile.phone || ''} onChange={e => set('phone', e.target.value)} placeholder="+91 98765 43210" />
        </FieldRow>
        <FieldRow label="City">
          <Input value={profile.city || ''} onChange={e => set('city', e.target.value)} placeholder="e.g. Bangalore, India" />
        </FieldRow>
        <FieldRow label="Avatar URL">
          <Input value={profile.avatarUrl || ''} onChange={e => set('avatarUrl', e.target.value)} placeholder="https://..." />
        </FieldRow>
      </div>
      <FieldRow label="Career Objective">
        <Textarea value={profile.careerObjective || ''} onChange={e => set('careerObjective', e.target.value)}
          placeholder="A brief statement of your career goals..." rows={3} />
      </FieldRow>
      <FieldRow label="Summary / Bio">
        <Textarea value={profile.summary || ''} onChange={e => set('summary', e.target.value)}
          placeholder="A short professional bio..." rows={4} />
      </FieldRow>
    </div>
  );
}

function EducationTab({ education, onChange }) {
  const add = () => onChange([...education, { ...EMPTY_EDUCATION, _id: uid() }]);
  const remove = (idx) => onChange(education.filter((_, i) => i !== idx));
  const update = (idx, field, val) => onChange(education.map((e, i) => i === idx ? { ...e, [field]: val } : e));

  return (
    <div className="space-y-5">
      <SectionHeader icon={GraduationCap} title="Education" subtitle="Your academic background" />
      <div className="space-y-3">
        {education.map((edu, idx) => (
          <CollapsibleCard
            key={edu.id || edu._id || idx}
            title={edu.institution || 'New Entry'}
            subtitle={edu.degree ? `${edu.degree}${edu.branch ? ` · ${edu.branch}` : ''}` : undefined}
            onDelete={() => remove(idx)}
            defaultOpen={!edu.institution}
          >
            <div className="grid grid-cols-1 sm:grid-cols-2 gap-3 mt-2">
              <FieldRow label="Institution" required>
                <Input value={edu.institution} onChange={e => update(idx, 'institution', e.target.value)} placeholder="University / College name" />
              </FieldRow>
              <FieldRow label="Degree">
                <Input value={edu.degree} onChange={e => update(idx, 'degree', e.target.value)} placeholder="e.g. B.Tech" />
              </FieldRow>
              <FieldRow label="Branch / Field">
                <Input value={edu.branch} onChange={e => update(idx, 'branch', e.target.value)} placeholder="e.g. Computer Science" />
              </FieldRow>
              <FieldRow label="Current Year / Semester">
                <Input value={edu.currentYearSemester} onChange={e => update(idx, 'currentYearSemester', e.target.value)} placeholder="e.g. 3rd Year / 6th Semester" />
              </FieldRow>
              <FieldRow label="Start Year">
                <Input value={edu.startYear} onChange={e => update(idx, 'startYear', e.target.value)} placeholder="2021" />
              </FieldRow>
              <FieldRow label="Graduation Year">
                <Input value={edu.graduationYear} onChange={e => update(idx, 'graduationYear', e.target.value)} placeholder="2025" />
              </FieldRow>
              <FieldRow label="GPA / Percentage">
                <Input value={edu.gpa} onChange={e => update(idx, 'gpa', e.target.value)} placeholder="8.5 / 10 or 85%" />
              </FieldRow>
              <FieldRow label="Relevant Coursework">
                <Input value={edu.relevantCoursework} onChange={e => update(idx, 'relevantCoursework', e.target.value)} placeholder="DSA, OS, DBMS, CN..." />
              </FieldRow>
            </div>
          </CollapsibleCard>
        ))}
      </div>
      <Button variant="outline" size="sm" onClick={add} type="button" className="w-full border-dashed">
        <Plus className="w-4 h-4" /> Add Education
      </Button>
    </div>
  );
}

function SkillsTab({ profile, onChange }) {
  const ts = profile.technicalSkills || { languages: [], frameworks: [], databases: [], developerTools: [], other: [] };
  const setTs = (k, v) => onChange({ ...profile, technicalSkills: { ...ts, [k]: v } });
  const setSoft = (v) => onChange({ ...profile, softSkills: v });

  const techFields = [
    { key: 'languages',      label: 'Programming Languages', placeholder: 'e.g. Python, JavaScript' },
    { key: 'frameworks',     label: 'Frameworks & Libraries', placeholder: 'e.g. React, Spring Boot' },
    { key: 'databases',      label: 'Databases',              placeholder: 'e.g. PostgreSQL, MongoDB' },
    { key: 'developerTools', label: 'Developer Tools',        placeholder: 'e.g. Git, Docker, VS Code' },
    { key: 'other',          label: 'Other Technical Skills', placeholder: 'e.g. REST APIs, CI/CD' },
  ];

  return (
    <div className="space-y-6">
      <SectionHeader icon={Code2} title="Skills" subtitle="Technical and soft skills" />
      <div>
        <h3 className="text-sm font-semibold text-navy-800 mb-4 uppercase tracking-wide">Technical Skills</h3>
        <div className="space-y-5">
          {techFields.map(({ key, label, placeholder }) => (
            <FieldRow key={key} label={label}>
              <TagInput values={ts[key] || []} onChange={v => setTs(key, v)} placeholder={placeholder} />
            </FieldRow>
          ))}
        </div>
      </div>
      <div className="border-t border-navy-100 pt-5">
        <h3 className="text-sm font-semibold text-navy-800 mb-4 uppercase tracking-wide">Soft Skills</h3>
        <TagInput values={profile.softSkills || []} onChange={setSoft} placeholder="e.g. Leadership, Communication" />
      </div>
    </div>
  );
}

function ProjectsTab({ projects, onChange }) {
  const add = () => onChange([...projects, { ...EMPTY_PROJECT, _id: uid() }]);
  const remove = (idx) => onChange(projects.filter((_, i) => i !== idx));
  const update = (idx, field, val) => onChange(projects.map((p, i) => i === idx ? { ...p, [field]: val } : p));

  return (
    <div className="space-y-5">
      <SectionHeader icon={FolderGit2} title="Projects" subtitle="Showcase your work" />
      <div className="space-y-3">
        {projects.map((proj, idx) => (
          <CollapsibleCard
            key={proj.id || proj._id || idx}
            title={proj.title || 'New Project'}
            subtitle={proj.technologies || undefined}
            onDelete={() => remove(idx)}
            defaultOpen={!proj.title}
          >
            <div className="grid grid-cols-1 sm:grid-cols-2 gap-3 mt-2">
              <FieldRow label="Project Title" required>
                <Input value={proj.title} onChange={e => update(idx, 'title', e.target.value)} placeholder="e.g. StudySync" />
              </FieldRow>
              <FieldRow label="Your Role">
                <Input value={proj.role} onChange={e => update(idx, 'role', e.target.value)} placeholder="e.g. Full-Stack Developer" />
              </FieldRow>
              <FieldRow label="Technologies Used">
                <Input value={proj.technologies} onChange={e => update(idx, 'technologies', e.target.value)} placeholder="React, Spring Boot, PostgreSQL..." />
              </FieldRow>
              <FieldRow label="Start Date">
                <Input type="date" value={proj.startDate} onChange={e => update(idx, 'startDate', e.target.value)} />
              </FieldRow>
              <FieldRow label="End Date">
                <Input type="date" value={proj.endDate} onChange={e => update(idx, 'endDate', e.target.value)} />
              </FieldRow>
              <FieldRow label="GitHub URL">
                <Input value={proj.githubUrl} onChange={e => update(idx, 'githubUrl', e.target.value)} placeholder="https://github.com/..." />
              </FieldRow>
              <FieldRow label="Live Demo URL">
                <Input value={proj.liveDemoUrl} onChange={e => update(idx, 'liveDemoUrl', e.target.value)} placeholder="https://..." />
              </FieldRow>
            </div>
            <div className="grid grid-cols-1 gap-3 mt-3">
              <FieldRow label="Description">
                <Textarea value={proj.description} onChange={e => update(idx, 'description', e.target.value)}
                  placeholder="What does this project do?" rows={2} />
              </FieldRow>
              <FieldRow label="Problem Statement">
                <Textarea value={proj.problemStatement} onChange={e => update(idx, 'problemStatement', e.target.value)}
                  placeholder="What problem does it solve?" rows={2} />
              </FieldRow>
              <FieldRow label="Key Contributions">
                <Textarea value={proj.keyContributions} onChange={e => update(idx, 'keyContributions', e.target.value)}
                  placeholder="Bullet points of your contributions..." rows={3} />
              </FieldRow>
            </div>
          </CollapsibleCard>
        ))}
      </div>
      <Button variant="outline" size="sm" onClick={add} type="button" className="w-full border-dashed">
        <Plus className="w-4 h-4" /> Add Project
      </Button>
    </div>
  );
}

function ExperienceTab({ experience, onChange }) {
  const add = () => onChange([...experience, { ...EMPTY_EXPERIENCE, _id: uid() }]);
  const remove = (idx) => onChange(experience.filter((_, i) => i !== idx));
  const update = (idx, field, val) => onChange(experience.map((e, i) => i === idx ? { ...e, [field]: val } : e));

  return (
    <div className="space-y-5">
      <SectionHeader icon={Briefcase} title="Work Experience" subtitle="Internships, jobs, and freelance work" />
      <div className="space-y-3">
        {experience.map((exp, idx) => (
          <CollapsibleCard
            key={exp.id || exp._id || idx}
            title={exp.organization || 'New Entry'}
            subtitle={exp.role ? `${exp.role}${exp.duration ? ` · ${exp.duration}` : ''}` : undefined}
            onDelete={() => remove(idx)}
            defaultOpen={!exp.organization}
          >
            <div className="grid grid-cols-1 sm:grid-cols-2 gap-3 mt-2">
              <FieldRow label="Organization" required>
                <Input value={exp.organization} onChange={e => update(idx, 'organization', e.target.value)} placeholder="Company / Organization name" />
              </FieldRow>
              <FieldRow label="Role / Position">
                <Input value={exp.role} onChange={e => update(idx, 'role', e.target.value)} placeholder="e.g. Software Engineering Intern" />
              </FieldRow>
              <FieldRow label="Duration">
                <Input value={exp.duration} onChange={e => update(idx, 'duration', e.target.value)} placeholder="e.g. Jun 2024 – Aug 2024" />
              </FieldRow>
            </div>
            <div className="grid grid-cols-1 gap-3 mt-3">
              <FieldRow label="Responsibilities">
                <Textarea value={exp.responsibilities} onChange={e => update(idx, 'responsibilities', e.target.value)}
                  placeholder="Your day-to-day responsibilities..." rows={3} />
              </FieldRow>
              <FieldRow label="Key Contributions">
                <Textarea value={exp.keyContributions} onChange={e => update(idx, 'keyContributions', e.target.value)}
                  placeholder="Measurable impact and achievements..." rows={3} />
              </FieldRow>
            </div>
          </CollapsibleCard>
        ))}
      </div>
      <Button variant="outline" size="sm" onClick={add} type="button" className="w-full border-dashed">
        <Plus className="w-4 h-4" /> Add Experience
      </Button>
    </div>
  );
}

function CertificationsTab({ certifications, onChange }) {
  const add = () => onChange([...certifications, { ...EMPTY_CERTIFICATION, _id: uid() }]);
  const remove = (idx) => onChange(certifications.filter((_, i) => i !== idx));
  const update = (idx, field, val) => onChange(certifications.map((c, i) => i === idx ? { ...c, [field]: val } : c));

  return (
    <div className="space-y-5">
      <SectionHeader icon={Award} title="Certifications" subtitle="Courses, certifications, and credentials" />
      <div className="space-y-3">
        {certifications.map((cert, idx) => (
          <CollapsibleCard
            key={cert.id || cert._id || idx}
            title={cert.name || 'New Certification'}
            subtitle={cert.issuingOrganization || undefined}
            onDelete={() => remove(idx)}
            defaultOpen={!cert.name}
          >
            <div className="grid grid-cols-1 sm:grid-cols-2 gap-3 mt-2">
              <FieldRow label="Certification Name" required>
                <Input value={cert.name} onChange={e => update(idx, 'name', e.target.value)} placeholder="e.g. AWS Solutions Architect" />
              </FieldRow>
              <FieldRow label="Issuing Organization">
                <Input value={cert.issuingOrganization} onChange={e => update(idx, 'issuingOrganization', e.target.value)} placeholder="e.g. Amazon Web Services" />
              </FieldRow>
              <FieldRow label="Issue Date">
                <Input type="date" value={cert.issueDate} onChange={e => update(idx, 'issueDate', e.target.value)} />
              </FieldRow>
              <FieldRow label="Credential ID">
                <Input value={cert.credentialId} onChange={e => update(idx, 'credentialId', e.target.value)} placeholder="Certificate ID / number" />
              </FieldRow>
              <FieldRow label="Credential URL" className="sm:col-span-2">
                <Input value={cert.credentialUrl} onChange={e => update(idx, 'credentialUrl', e.target.value)} placeholder="https://..." />
              </FieldRow>
            </div>
          </CollapsibleCard>
        ))}
      </div>
      <Button variant="outline" size="sm" onClick={add} type="button" className="w-full border-dashed">
        <Plus className="w-4 h-4" /> Add Certification
      </Button>
    </div>
  );
}

function AchievementsTab({ achievements, onChange }) {
  const add = () => onChange([...achievements, { ...EMPTY_ACHIEVEMENT, _id: uid() }]);
  const remove = (idx) => onChange(achievements.filter((_, i) => i !== idx));
  const update = (idx, field, val) => onChange(achievements.map((a, i) => i === idx ? { ...a, [field]: val } : a));

  return (
    <div className="space-y-5">
      <SectionHeader icon={CheckCircle2} title="Achievements" subtitle="Awards, honours, and recognitions" />
      <div className="space-y-3">
        {achievements.map((ach, idx) => (
          <CollapsibleCard
            key={ach.id || ach._id || idx}
            title={ach.title || 'New Achievement'}
            subtitle={ach.type ? `${ach.type}${ach.date ? ` · ${ach.date}` : ''}` : undefined}
            onDelete={() => remove(idx)}
            defaultOpen={!ach.title}
          >
            <div className="grid grid-cols-1 sm:grid-cols-2 gap-3 mt-2">
              <FieldRow label="Title" required>
                <Input value={ach.title} onChange={e => update(idx, 'title', e.target.value)} placeholder="e.g. Hackathon Winner" />
              </FieldRow>
              <FieldRow label="Type">
                <Input value={ach.type} onChange={e => update(idx, 'type', e.target.value)} placeholder="e.g. Hackathon, Scholarship, Honor..." />
              </FieldRow>
              <FieldRow label="Date">
                <Input type="date" value={ach.date} onChange={e => update(idx, 'date', e.target.value)} />
              </FieldRow>
              <FieldRow label="Description">
                <Textarea value={ach.description} onChange={e => update(idx, 'description', e.target.value)}
                  placeholder="Briefly describe this achievement..." rows={2} />
              </FieldRow>
            </div>
          </CollapsibleCard>
        ))}
      </div>
      <Button variant="outline" size="sm" onClick={add} type="button" className="w-full border-dashed">
        <Plus className="w-4 h-4" /> Add Achievement
      </Button>
    </div>
  );
}

function LinksTab({ profile, onChange }) {
  const set = (k, v) => onChange({ ...profile, [k]: v });

  let otherLinks = [];
  try { otherLinks = JSON.parse(profile.otherLinks || '[]'); } catch { otherLinks = []; }
  if (!Array.isArray(otherLinks)) otherLinks = [];

  const addOther = () => {
    const updated = [...otherLinks, { label: '', url: '' }];
    set('otherLinks', JSON.stringify(updated));
  };
  const removeOther = (idx) => {
    const updated = otherLinks.filter((_, i) => i !== idx);
    set('otherLinks', JSON.stringify(updated));
  };
  const updateOther = (idx, field, val) => {
    const updated = otherLinks.map((l, i) => i === idx ? { ...l, [field]: val } : l);
    set('otherLinks', JSON.stringify(updated));
  };

  return (
    <div className="space-y-5">
      <SectionHeader icon={Link} title="Links & Social" subtitle="Your online presence and portfolio" />
      <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
        <FieldRow label="LinkedIn">
          <Input value={profile.linkedin || ''} onChange={e => set('linkedin', e.target.value)}
            placeholder="https://linkedin.com/in/..." />
        </FieldRow>
        <FieldRow label="GitHub">
          <Input value={profile.github || ''} onChange={e => set('github', e.target.value)}
            placeholder="https://github.com/..." />
        </FieldRow>
        <FieldRow label="Portfolio / Website">
          <Input value={profile.portfolio || ''} onChange={e => set('portfolio', e.target.value)}
            placeholder="https://yourname.dev" />
        </FieldRow>
      </div>

      <div className="border-t border-navy-100 pt-5">
        <h3 className="text-sm font-semibold text-navy-800 mb-4">Other Links</h3>
        <div className="space-y-3">
          {otherLinks.map((link, idx) => (
            <div key={idx} className="flex gap-2 items-start">
              <div className="flex-1 grid grid-cols-2 gap-2">
                <Input value={link.label} onChange={e => updateOther(idx, 'label', e.target.value)} placeholder="Label (e.g. LeetCode)" />
                <Input value={link.url} onChange={e => updateOther(idx, 'url', e.target.value)} placeholder="https://..." />
              </div>
              <button
                type="button"
                onClick={() => removeOther(idx)}
                className="mt-1 p-2 rounded-lg text-navy-400 hover:text-rose-500 hover:bg-rose-50 transition-colors"
              >
                <Trash2 className="w-4 h-4" />
              </button>
            </div>
          ))}
        </div>
        <Button variant="outline" size="sm" onClick={addOther} type="button" className="mt-3 border-dashed">
          <Plus className="w-4 h-4" /> Add Link
        </Button>
      </div>
    </div>
  );
}

// ─────────────────────── completion bar ─────────────────────────

function CompletionBar({ percent }) {
  const color = percent < 40 ? 'bg-rose-400' : percent < 70 ? 'bg-amber-400' : 'bg-emerald-500';
  return (
    <div className="bg-white border border-navy-200 rounded-2xl px-5 py-4 flex items-center gap-4 shadow-sm">
      <div className="flex-1">
        <div className="flex justify-between items-center mb-1.5">
          <span className="text-sm font-medium text-navy-700">Profile Completion</span>
          <span className="text-sm font-semibold text-navy-900">{percent}%</span>
        </div>
        <div className="h-2 bg-navy-100 rounded-full overflow-hidden">
          <div
            className={`h-full rounded-full transition-all duration-500 ${color}`}
            style={{ width: `${percent}%` }}
          />
        </div>
      </div>
      {percent === 100 && (
        <CheckCircle2 className="w-5 h-5 text-emerald-500 flex-shrink-0" />
      )}
    </div>
  );
}

// ─────────────────────── main component ─────────────────────────

export default function StudentProfilePage() {
  const toast = useToast();
  const [activeTab, setActiveTab] = useState('personal');
  const [profile, setProfile] = useState(null);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState(null);
  const [dirty, setDirty] = useState(false);

  // Load profile on mount
  useEffect(() => {
    setLoading(true);
    setError(null);
    getProfile()
      .then(data => setProfile(normalise(data)))
      .catch(err => setError(err.message || 'Failed to load profile.'))
      .finally(() => setLoading(false));
  }, []);

  // Normalise API response so every list field is always an array
  function normalise(data) {
    return {
      ...data,
      education:       Array.isArray(data.education)       ? data.education       : [],
      projects:        Array.isArray(data.projects)        ? data.projects        : [],
      experience:      Array.isArray(data.experience)      ? data.experience      : [],
      certifications:  Array.isArray(data.certifications)  ? data.certifications  : [],
      achievements:    Array.isArray(data.achievements)    ? data.achievements    : [],
      softSkills:      Array.isArray(data.softSkills)      ? data.softSkills      : [],
      technicalSkills: data.technicalSkills && typeof data.technicalSkills === 'object'
        ? data.technicalSkills
        : { languages: [], frameworks: [], databases: [], developerTools: [], other: [] },
    };
  }

  const handleChange = useCallback((updated) => {
    setProfile(updated);
    setDirty(true);
  }, []);

  const handleSave = async () => {
    if (!profile) return;
    setSaving(true);
    try {
      const saved = await saveProfile(profile);
      setProfile(normalise(saved || profile));
      setDirty(false);
      toast.success('Profile saved successfully!');
    } catch (err) {
      toast.error(err.message || 'Failed to save profile.');
    } finally {
      setSaving(false);
    }
  };

  const handleReload = async () => {
    setLoading(true);
    setError(null);
    try {
      const data = await getProfile();
      setProfile(normalise(data));
      setDirty(false);
      toast.info('Profile reloaded.');
    } catch (err) {
      setError(err.message || 'Failed to reload profile.');
    } finally {
      setLoading(false);
    }
  };

  if (loading) {
    return (
      <div className="flex flex-col items-center justify-center min-h-[60vh] gap-4">
        <LoadingSpinner size="lg" />
        <p className="text-sm text-navy-500">Loading your profile…</p>
      </div>
    );
  }

  if (error) {
    return (
      <div className="flex flex-col items-center justify-center min-h-[60vh] gap-4 text-center px-4">
        <div className="w-14 h-14 rounded-2xl bg-rose-50 flex items-center justify-center">
          <AlertCircle className="w-7 h-7 text-rose-500" />
        </div>
        <div>
          <p className="text-base font-semibold text-navy-900">Failed to load profile</p>
          <p className="text-sm text-navy-500 mt-1">{error}</p>
        </div>
        <Button variant="outline" onClick={handleReload}>
          <RefreshCw className="w-4 h-4" /> Try Again
        </Button>
      </div>
    );
  }

  const completion = calcCompletion(profile);

  const tabContent = {
    personal:       <PersonalTab      profile={profile}                       onChange={handleChange} />,
    education:      <EducationTab     education={profile.education}           onChange={edu => handleChange({ ...profile, education: edu })} />,
    skills:         <SkillsTab        profile={profile}                       onChange={handleChange} />,
    projects:       <ProjectsTab      projects={profile.projects}             onChange={proj => handleChange({ ...profile, projects: proj })} />,
    experience:     <ExperienceTab    experience={profile.experience}         onChange={exp => handleChange({ ...profile, experience: exp })} />,
    certifications: <CertificationsTab certifications={profile.certifications} onChange={certs => handleChange({ ...profile, certifications: certs })} />,
    achievements:   <AchievementsTab  achievements={profile.achievements}     onChange={ach => handleChange({ ...profile, achievements: ach })} />,
    links:          <LinksTab         profile={profile}                       onChange={handleChange} />,
  };

  return (
    <div className="max-w-5xl mx-auto px-4 py-6 space-y-5">
      {/* Header */}
      <div className="flex items-start justify-between gap-4 flex-wrap">
        <div>
          <h1 className="text-2xl font-bold text-navy-900">My Profile</h1>
          <p className="text-sm text-navy-500 mt-0.5">Manage your student profile and showcase your work</p>
        </div>
        <div className="flex items-center gap-2">
          {dirty && (
            <span className="hidden sm:inline-flex items-center gap-1.5 text-xs text-amber-600 bg-amber-50 border border-amber-200 px-3 py-1.5 rounded-full font-medium">
              <Edit3 className="w-3.5 h-3.5" /> Unsaved changes
            </span>
          )}
          <Button variant="outline" size="sm" onClick={handleReload} disabled={saving}>
            <RefreshCw className={`w-4 h-4 ${saving ? 'animate-spin' : ''}`} />
            Reload
          </Button>
          <Button variant="primary" size="sm" onClick={handleSave} disabled={saving || !dirty}>
            {saving ? <RefreshCw className="w-4 h-4 animate-spin" /> : <Save className="w-4 h-4" />}
            {saving ? 'Saving…' : 'Save'}
          </Button>
        </div>
      </div>

      {/* Profile completion bar */}
      <CompletionBar percent={completion} />

      {/* Avatar preview (if set) + name pill */}
      {(profile.avatarUrl || profile.fullName) && (
        <div className="flex items-center gap-4 bg-gradient-to-r from-primary-50 to-purple-50 border border-primary-100 rounded-2xl px-5 py-4">
          {profile.avatarUrl && (
            <img
              src={profile.avatarUrl}
              alt={profile.fullName || 'Avatar'}
              className="w-14 h-14 rounded-full object-cover border-2 border-white shadow"
              onError={e => { e.currentTarget.style.display = 'none'; }}
            />
          )}
          <div>
            <p className="text-base font-semibold text-navy-900">{profile.fullName || '—'}</p>
            {profile.headline && <p className="text-sm text-primary-600 mt-0.5">{profile.headline}</p>}
            {profile.email   && <p className="text-xs text-navy-500 mt-0.5">{profile.email}</p>}
          </div>
        </div>
      )}

      {/* Tab bar */}
      <div className="relative">
        <div className="flex gap-1 overflow-x-auto pb-1 scrollbar-hide">
          {TABS.map(({ id, label, icon: Icon }) => {
            const active = activeTab === id;
            return (
              <button
                key={id}
                onClick={() => setActiveTab(id)}
                className={`flex items-center gap-1.5 px-4 py-2 rounded-xl text-sm font-medium whitespace-nowrap transition-all
                  ${active
                    ? 'bg-primary-600 text-white shadow-sm'
                    : 'text-navy-600 hover:text-navy-900 hover:bg-navy-100/70'
                  }`}
              >
                <Icon className="w-4 h-4 flex-shrink-0" />
                {label}
              </button>
            );
          })}
        </div>
      </div>

      {/* Tab content */}
      <Card className="p-6 rounded-2xl border border-navy-200 shadow-sm">
        {tabContent[activeTab]}
      </Card>

      {/* Bottom save bar (mobile-friendly sticky) */}
      {dirty && (
        <div className="sticky bottom-4 flex justify-end">
          <div className="bg-white border border-navy-200 shadow-lg rounded-2xl px-4 py-3 flex items-center gap-3">
            <span className="text-sm text-navy-600">You have unsaved changes.</span>
            <Button variant="primary" size="sm" onClick={handleSave} disabled={saving}>
              {saving ? <RefreshCw className="w-4 h-4 animate-spin" /> : <Save className="w-4 h-4" />}
              {saving ? 'Saving…' : 'Save Now'}
            </Button>
          </div>
        </div>
      )}
    </div>
  );
}
