/** Resume data and exports are persisted and served by the authenticated Spring API. */
import { EMPTY_RESUME, CV_TEMPLATES } from '../data/cvData';

const API_BASE = '/api/resumes';
const PROFILE_API = '/api/profile';
const authHeaders = () => {
  const token = localStorage.getItem('token') || localStorage.getItem('studysync_auth_token');
  return token ? { Authorization: `Bearer ${token}` } : {};
};
const readResponse = async (response) => {
  const body = await response.json().catch(() => ({}));
  if (!response.ok || body.success === false) throw new Error(body.message || `Resume request failed (${response.status}).`);
  return body.data;
};
const request = async (path, options = {}) => {
  const headers = { ...authHeaders(), ...(options.body ? { 'Content-Type': 'application/json' } : {}), ...options.headers };
  return readResponse(await fetch(`${API_BASE}${path}`, { ...options, headers }));
};

export const getResumes = () => request('');
export const getResumeById = (id) => request(`/${encodeURIComponent(id)}`);
export const saveResume = (resumeData) => {
  const isNumeric = resumeData.id != null && String(resumeData.id) !== 'new' && !String(resumeData.id).startsWith('cv-draft-') && Number.isFinite(Number(resumeData.id));
  const payload = { ...resumeData };
  if (!isNumeric) {
    delete payload.id;
  } else {
    payload.id = Number(resumeData.id);
  }
  return request(isNumeric ? `/${encodeURIComponent(resumeData.id)}` : '', {
    method: isNumeric ? 'PUT' : 'POST',
    body: JSON.stringify(payload),
  });
};
export const duplicateResume = (id) => request(`/${encodeURIComponent(id)}/duplicate`, { method: 'POST' });
export const deleteResume = (id) => request(`/${encodeURIComponent(id)}`, { method: 'DELETE' });
export const downloadResumePdf = async (id, title = 'Resume') => {
  const response = await fetch(`${API_BASE}/${encodeURIComponent(id)}/pdf`, { headers: authHeaders() });
  if (!response.ok) {
    const body = await response.json().catch(() => ({}));
    throw new Error(body.message || `PDF export failed (${response.status}).`);
  }
  const blob = await response.blob();
  if (blob.type && blob.type !== 'application/pdf') throw new Error('The server did not return a PDF document.');
  const url = window.URL.createObjectURL(blob);
  const anchor = document.createElement('a');
  anchor.href = url;
  anchor.download = `${(title || 'Resume').replace(/[^a-zA-Z0-9.-]/g, '_')}.pdf`;
  document.body.appendChild(anchor);
  anchor.click();
  anchor.remove();
  window.setTimeout(() => window.URL.revokeObjectURL(url), 1000);
  return { success: true };
};
export const createBlankResume = (templateId = 'modern-blue') => ({
  ...JSON.parse(JSON.stringify(EMPTY_RESUME)), id: 'new', templateId, title: 'My Professional Resume', updatedAt: new Date().toISOString(),
});
export const getTemplates = () => CV_TEMPLATES;

/** Fetch the student's saved profile from /api/profile */
export const getStudentProfile = async () => {
  const response = await fetch(PROFILE_API, { headers: authHeaders() });
  const body = await response.json().catch(() => ({}));
  if (!response.ok || body.success === false) throw new Error(body.message || `Profile load failed (${response.status}).`);
  return body.data;
};

/**
 * Map a StudentProfile from /api/profile into the resume data shape.
 * Returns { resumePatch, sectionsPopulated, missingSections }
 */
export const mapProfileToResume = (profile) => {
  if (!profile) return { resumePatch: {}, sectionsPopulated: 0, missingSections: [] };

  const sectionsPopulated = [];
  const missingSections = [];

  const patch = JSON.parse(JSON.stringify(EMPTY_RESUME));

  // ---- Personal Info ----
  const pi = profile.personalInfo || profile;
  const hasPersonal = Boolean(
    pi.fullName || profile.fullName ||
    pi.email || profile.email ||
    pi.phone || profile.phone ||
    pi.headline || profile.headline
  );
  if (hasPersonal) {
    patch.personalInfo = {
      fullName: pi.fullName || profile.fullName || '',
      title: pi.headline || profile.headline || pi.title || profile.title || '',
      email: pi.email || profile.email || '',
      phone: pi.phone || profile.phone || '',
      location: pi.location || profile.location || pi.city || profile.city || '',
      linkedin: pi.linkedin || profile.linkedin || '',
      github: pi.github || profile.github || '',
      website: pi.portfolio || profile.portfolio || pi.website || profile.website || '',
    };
    patch.summary = pi.professionalSummary || profile.professionalSummary ||
      pi.careerObjective || profile.careerObjective ||
      pi.summary || profile.summary || '';
    sectionsPopulated.push('Personal Info');
  } else {
    missingSections.push('Personal Info');
  }

  // ---- Education ----
  const eduList = profile.education || [];
  if (eduList.length > 0) {
    patch.education = eduList.map((e, i) => ({
      id: e.id || `edu-profile-${i}`,
      degree: [e.degree, e.branch].filter(Boolean).join(', ') || e.degree || '',
      institution: e.institution || e.collegeName || '',
      location: e.location || '',
      startDate: e.startDate || (e.startYear ? String(e.startYear) : ''),
      endDate: e.endDate || (e.graduationYear ? String(e.graduationYear) : (e.currentYearSemester ? `Expected ${e.currentYearSemester}` : '')),
      gpa: e.gpa || e.cgpa || e.percentage || '',
      highlights: e.highlights || e.relevantCoursework || '',
    }));
    sectionsPopulated.push('Education');
  } else {
    missingSections.push('Education');
  }

  // ---- Technical Skills ----
  const ts = profile.technicalSkills || {};
  const languages = Array.isArray(ts.languages) ? ts.languages : (typeof ts.languages === 'string' ? ts.languages.split(',').map(s=>s.trim()).filter(Boolean) : []);
  const frameworks = Array.isArray(ts.frameworks) ? ts.frameworks : (typeof ts.frameworks === 'string' ? ts.frameworks.split(',').map(s=>s.trim()).filter(Boolean) : []);
  const developerTools = Array.isArray(ts.developerTools || ts.tools) ? (ts.developerTools || ts.tools) : (typeof (ts.developerTools || ts.tools) === 'string' ? (ts.developerTools || ts.tools).split(',').map(s=>s.trim()).filter(Boolean) : []);
  const databases = Array.isArray(ts.databases) ? ts.databases : (typeof ts.databases === 'string' ? ts.databases.split(',').map(s=>s.trim()).filter(Boolean) : []);

  if (languages.length || frameworks.length || developerTools.length || databases.length) {
    patch.technicalSkills = { languages, frameworks, developerTools, databases };
    sectionsPopulated.push('Technical Skills');
  } else {
    missingSections.push('Technical Skills');
  }

  // ---- Soft Skills ----
  const ss = profile.softSkills || [];
  if (ss.length > 0) {
    patch.softSkills = Array.isArray(ss) ? ss : ss.split(',').map(s => s.trim()).filter(Boolean);
    sectionsPopulated.push('Soft Skills');
  } else {
    missingSections.push('Soft Skills');
  }

  // ---- Projects ----
  const projList = profile.projects || [];
  if (projList.length > 0) {
    patch.projects = projList.map((p, i) => ({
      id: p.id || `proj-profile-${i}`,
      title: p.title || '',
      techStack: Array.isArray(p.technologies) ? p.technologies.join(', ') : (p.technologies || p.techStack || ''),
      link: p.githubUrl || p.liveDemoUrl || p.link || '',
      startDate: p.startDate || '',
      endDate: p.endDate || '',
      bullets: Array.isArray(p.bullets) && p.bullets.length > 0 ? p.bullets : [
        p.description,
        p.problemStatement,
        p.keyContributions,
        p.role ? `Role: ${p.role}` : null,
        p.liveDemoUrl && p.liveDemoUrl !== p.githubUrl ? `Live Demo: ${p.liveDemoUrl}` : null,
      ].filter(Boolean),
    }));
    sectionsPopulated.push('Projects');
  } else {
    missingSections.push('Projects');
  }

  // ---- Experience ----
  const expList = profile.experience || [];
  if (expList.length > 0) {
    patch.experience = expList.map((e, i) => ({
      id: e.id || `exp-profile-${i}`,
      role: e.role || e.jobTitle || '',
      company: e.organization || e.company || '',
      location: e.location || '',
      startDate: e.startDate || e.duration || '',
      endDate: e.endDate || '',
      current: Boolean(e.current),
      bullets: Array.isArray(e.bullets) && e.bullets.length > 0 ? e.bullets : [e.responsibilities, e.keyContributions].filter(Boolean),
    }));
    sectionsPopulated.push('Experience');
  } else {
    missingSections.push('Experience');
  }

  // ---- Certifications ----
  const certList = profile.certifications || [];
  if (certList.length > 0) {
    patch.certifications = certList.map((c, i) => ({
      id: c.id || `cert-profile-${i}`,
      name: c.name || '',
      issuer: c.issuingOrganization || c.issuer || '',
      date: c.issueDate || c.date || '',
      credentialUrl: c.credentialUrl || '',
    }));
    sectionsPopulated.push('Certifications');
  } else {
    missingSections.push('Certifications');
  }

  // ---- Achievements ----
  const achList = profile.achievements || [];
  if (achList.length > 0) {
    patch.achievements = achList.map(a =>
      typeof a === 'string' ? a : [a.title, a.description].filter(Boolean).join(' — ') || a.title || ''
    ).filter(Boolean);
    sectionsPopulated.push('Achievements');
  } else {
    missingSections.push('Achievements');
  }

  return { resumePatch: patch, sectionsPopulated, missingSections };
};

export default { getResumes, getResumeById, saveResume, duplicateResume, deleteResume, downloadResumePdf, createBlankResume, getTemplates, getStudentProfile, mapProfileToResume };
