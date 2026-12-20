import React, { useState, useEffect, useCallback } from 'react';
import { useParams, useNavigate, useSearchParams, Link } from 'react-router-dom';
import {
  FileText,
  Save,
  Eye,
  Printer,
  ArrowLeft,
  Plus,
  Trash2,
  CheckCircle2,
  AlertCircle,
  GraduationCap,
  Briefcase,
  Code2,
  FolderGit2,
  Award,
  User,
  Sparkles,
  ExternalLink,
  ChevronDown,
  ChevronUp,
  Layout,
  RefreshCw,
} from 'lucide-react';
import { Card, CardHeader, CardTitle, CardContent } from '../../components/ui/Card';
import Button from '../../components/ui/Button';
import Input from '../../components/ui/Input';
import Badge from '../../components/ui/Badge';
import LoadingSpinner from '../../components/ui/LoadingSpinner';
import ResumePreview from '../../components/cv/ResumePreview';
import { useToast } from '../../context/ToastContext';
import {
  getResumeById,
  saveResume,
  downloadResumePdf,
  createBlankResume,
  getTemplates,
  getStudentProfile,
  mapProfileToResume,
} from '../../services/cvService';

export const CVEditorPage = () => {
  const { id } = useParams();
  const [searchParams] = useSearchParams();
  const navigate = useNavigate();
  const toast = useToast();

  const isNew = !id || id === 'new';
  const queryTemplate = searchParams.get('template') || 'modern-blue';

  const [resume, setResume] = useState(null);
  const [loading, setLoading] = useState(true);
  const [isSaving, setIsSaving] = useState(false);
  const [isExporting, setIsExporting] = useState(false);
  const [activeTab, setActiveTab] = useState('personal'); // 'personal'|'summary'|'education'|'skills'|'projects'|'experience'|'certs'
  const [mobileView, setMobileView] = useState('editor'); // 'editor' | 'preview'
  const [errors, setErrors] = useState({});

  // Auto-fill state
  const [isAutoFilling, setIsAutoFilling] = useState(false);
  const [autoFillResult, setAutoFillResult] = useState(null);
  const [showAutoFillBanner, setShowAutoFillBanner] = useState(false);
  const [pendingProfilePatch, setPendingProfilePatch] = useState(null);

  const templates = getTemplates();

  // Load resume data on mount
  useEffect(() => {
    let isMounted = true;
    const loadResume = async () => {
      try {
        setLoading(true);
        if (isNew) {
          const fresh = createBlankResume(queryTemplate);
          if (isMounted) setResume(fresh);
        } else {
          const data = await getResumeById(id);
          if (isMounted) setResume(data);
        }
      } catch (err) {
        toast.error(err.message || 'Failed to load resume');
        navigate('/cv-builder');
      } finally {
        if (isMounted) setLoading(false);
      }
    };

    loadResume();
    return () => {
      isMounted = false;
    };
  }, [id, isNew, queryTemplate]);

  // Form field update helpers
  const handlePersonalInfoChange = (field, value) => {
    setResume((prev) => ({
      ...prev,
      personalInfo: {
        ...prev.personalInfo,
        [field]: value,
      },
    }));

    if (errors[field]) {
      setErrors((prev) => {
        const next = { ...prev };
        delete next[field];
        return next;
      });
    }
  };

  const handleTemplateChange = (templateId) => {
    setResume((prev) => ({
      ...prev,
      templateId,
    }));
  };

  // Education Helpers
  const handleAddEducation = () => {
    setResume((prev) => ({
      ...prev,
      education: [
        ...prev.education,
        {
          id: `edu-${Date.now()}`,
          degree: '',
          institution: '',
          location: '',
          startDate: '',
          endDate: '',
          gpa: '',
          highlights: '',
        },
      ],
    }));
  };

  const handleUpdateEducation = (index, field, value) => {
    setResume((prev) => {
      const updated = [...prev.education];
      updated[index] = { ...updated[index], [field]: value };
      return { ...prev, education: updated };
    });
  };

  const handleRemoveEducation = (index) => {
    setResume((prev) => ({
      ...prev,
      education: prev.education.filter((_, i) => i !== index),
    }));
  };

  // Technical Skills Helpers
  const handleSkillsChange = (category, valueString) => {
    const list = valueString
      .split(',')
      .map((s) => s.trim())
      .filter(Boolean);

    setResume((prev) => ({
      ...prev,
      technicalSkills: {
        ...prev.technicalSkills,
        [category]: list,
      },
    }));
  };

  // Soft Skills
  const handleSoftSkillsChange = (valueString) => {
    const list = valueString
      .split(',')
      .map((s) => s.trim())
      .filter(Boolean);

    setResume((prev) => ({
      ...prev,
      softSkills: list,
    }));
  };

  // Projects Helpers
  const handleAddProject = () => {
    setResume((prev) => ({
      ...prev,
      projects: [
        ...prev.projects,
        {
          id: `proj-${Date.now()}`,
          title: '',
          techStack: '',
          link: '',
          startDate: '',
          endDate: '',
          bullets: [''],
        },
      ],
    }));
  };

  const handleUpdateProject = (index, field, value) => {
    setResume((prev) => {
      const updated = [...prev.projects];
      updated[index] = { ...updated[index], [field]: value };
      return { ...prev, projects: updated };
    });
  };

  const handleProjectBulletChange = (projIndex, bulletIndex, value) => {
    setResume((prev) => {
      const updated = [...prev.projects];
      const bullets = [...(updated[projIndex].bullets || [])];
      bullets[bulletIndex] = value;
      updated[projIndex] = { ...updated[projIndex], bullets };
      return { ...prev, projects: updated };
    });
  };

  const handleAddProjectBullet = (projIndex) => {
    setResume((prev) => {
      const updated = [...prev.projects];
      const bullets = [...(updated[projIndex].bullets || []), ''];
      updated[projIndex] = { ...updated[projIndex], bullets };
      return { ...prev, projects: updated };
    });
  };

  const handleRemoveProjectBullet = (projIndex, bulletIndex) => {
    setResume((prev) => {
      const updated = [...prev.projects];
      const bullets = updated[projIndex].bullets.filter((_, i) => i !== bulletIndex);
      updated[projIndex] = { ...updated[projIndex], bullets };
      return { ...prev, projects: updated };
    });
  };

  const handleRemoveProject = (index) => {
    setResume((prev) => ({
      ...prev,
      projects: prev.projects.filter((_, i) => i !== index),
    }));
  };

  // Experience Helpers
  const handleAddExperience = () => {
    setResume((prev) => ({
      ...prev,
      experience: [
        ...prev.experience,
        {
          id: `exp-${Date.now()}`,
          role: '',
          company: '',
          location: '',
          startDate: '',
          endDate: '',
          current: false,
          bullets: [''],
        },
      ],
    }));
  };

  const handleUpdateExperience = (index, field, value) => {
    setResume((prev) => {
      const updated = [...prev.experience];
      updated[index] = { ...updated[index], [field]: value };
      return { ...prev, experience: updated };
    });
  };

  const handleExperienceBulletChange = (expIndex, bulletIndex, value) => {
    setResume((prev) => {
      const updated = [...prev.experience];
      const bullets = [...(updated[expIndex].bullets || [])];
      bullets[bulletIndex] = value;
      updated[expIndex] = { ...updated[expIndex], bullets };
      return { ...prev, experience: updated };
    });
  };

  const handleAddExperienceBullet = (expIndex) => {
    setResume((prev) => {
      const updated = [...prev.experience];
      const bullets = [...(updated[expIndex].bullets || []), ''];
      updated[expIndex] = { ...updated[expIndex], bullets };
      return { ...prev, experience: updated };
    });
  };

  const handleRemoveExperienceBullet = (expIndex, bulletIndex) => {
    setResume((prev) => {
      const updated = [...prev.experience];
      const bullets = updated[expIndex].bullets.filter((_, i) => i !== bulletIndex);
      updated[expIndex] = { ...updated[expIndex], bullets };
      return { ...prev, experience: updated };
    });
  };

  const handleRemoveExperience = (index) => {
    setResume((prev) => ({
      ...prev,
      experience: prev.experience.filter((_, i) => i !== index),
    }));
  };

  // Certifications & Achievements
  const handleAddCertification = () => {
    setResume((prev) => ({
      ...prev,
      certifications: [
        ...prev.certifications,
        {
          id: `cert-${Date.now()}`,
          name: '',
          issuer: '',
          date: '',
          credentialUrl: '',
        },
      ],
    }));
  };

  const handleUpdateCertification = (index, field, value) => {
    setResume((prev) => {
      const updated = [...prev.certifications];
      updated[index] = { ...updated[index], [field]: value };
      return { ...prev, certifications: updated };
    });
  };

  const handleRemoveCertification = (index) => {
    setResume((prev) => ({
      ...prev,
      certifications: prev.certifications.filter((_, i) => i !== index),
    }));
  };

  const handleAchievementsChange = (text) => {
    const list = text
      .split('\n')
      .map((s) => s.trim())
      .filter(Boolean);

    setResume((prev) => ({
      ...prev,
      achievements: list,
    }));
  };

  // Validation
  const validateForm = () => {
    const newErrors = {};
    if (!resume.personalInfo.fullName?.trim()) {
      newErrors.fullName = 'Full Name is required.';
    }
    if (!resume.personalInfo.email?.trim()) {
      newErrors.email = 'Email address is required.';
    } else if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(resume.personalInfo.email.trim())) {
      newErrors.email = 'Enter a valid email address.';
    }
    setErrors(newErrors);
    return Object.keys(newErrors).length === 0;
  };

  // Save handler
  const handleSave = async (showSuccessToast = true) => {
    if (!validateForm()) {
      toast.error('Please fill in required fields (Name & Email) before saving.');
      setActiveTab('personal');
      return false;
    }

    setIsSaving(true);
    try {
      const saved = await saveResume(resume);
      setResume(saved);
      if (showSuccessToast) {
        toast.success('Your resume changes have been saved!', 'Draft Saved');
      }
      if (isNew) {
        navigate(`/cv-builder/${saved.id}/edit`, { replace: true });
      }
      return saved;
    } catch (err) {
      toast.error(err.message || 'Failed to save resume changes.');
      return false;
    } finally {
      setIsSaving(false);
    }
  };

  const handleExportPDF = async () => {
    if (isExporting || isSaving) return;
    setIsExporting(true);
    try {
      const saved = await handleSave(false);
      if (!saved) return;
      await downloadResumePdf(saved.id, saved.title);
      toast.success('Resume PDF downloaded successfully!');
    } catch (err) {
      toast.error(err.message || 'Could not export PDF.');
    } finally {
      setIsExporting(false);
    }
  };

  // ---- Auto-Fill from Profile ----
  const applyProfilePatch = (patch) => {
    if (!patch) return;
    setResume((prev) => {
      const base = prev || createBlankResume(queryTemplate);
      return {
        ...base,
        personalInfo: {
          ...base.personalInfo,
          fullName: patch.personalInfo?.fullName || base.personalInfo?.fullName || '',
          title: patch.personalInfo?.title || base.personalInfo?.title || '',
          email: patch.personalInfo?.email || base.personalInfo?.email || '',
          phone: patch.personalInfo?.phone || base.personalInfo?.phone || '',
          location: patch.personalInfo?.location || base.personalInfo?.location || '',
          linkedin: patch.personalInfo?.linkedin || base.personalInfo?.linkedin || '',
          github: patch.personalInfo?.github || base.personalInfo?.github || '',
          website: patch.personalInfo?.website || base.personalInfo?.website || '',
        },
        summary: patch.summary || base.summary || '',
        education: patch.education && patch.education.length > 0 ? patch.education : base.education,
        technicalSkills: patch.technicalSkills && Object.keys(patch.technicalSkills).length > 0 ? patch.technicalSkills : base.technicalSkills,
        softSkills: patch.softSkills && patch.softSkills.length > 0 ? patch.softSkills : base.softSkills,
        projects: patch.projects && patch.projects.length > 0 ? patch.projects : base.projects,
        experience: patch.experience && patch.experience.length > 0 ? patch.experience : base.experience,
        certifications: patch.certifications && patch.certifications.length > 0 ? patch.certifications : base.certifications,
        achievements: patch.achievements && patch.achievements.length > 0 ? patch.achievements : base.achievements,
      };
    });
  };

  const handleAutoFillFromProfile = async (force = false) => {
    if (isAutoFilling) return;

    // If resume already has content and not forced, ask confirmation
    const hasExistingContent = resume?.personalInfo?.fullName || resume?.education?.some(e => e.degree);
    if (hasExistingContent && !force) {
      setIsAutoFilling(true);
      try {
        const profile = await getStudentProfile();
        const { resumePatch, sectionsPopulated, missingSections } = mapProfileToResume(profile);
        setPendingProfilePatch({ patch: resumePatch, sectionsPopulated, missingSections });
        // Show inline confirmation
        const confirmed = window.confirm(
          `Auto-Fill will import data from your profile into this resume.\n\nSections to populate: ${sectionsPopulated.join(', ') || 'none'}\n\nThis will overwrite existing resume data in those sections. Continue?`
        );
        if (confirmed) {
          applyProfilePatch(resumePatch);
          setAutoFillResult({ sectionsPopulated, missingSections });
          setShowAutoFillBanner(true);
          toast.success(`Profile imported successfully! ${sectionsPopulated.length} sections populated.`, 'Auto-Fill Complete');
        }
        setPendingProfilePatch(null);
      } catch (err) {
        toast.error(err.message || 'Could not load profile data.');
      } finally {
        setIsAutoFilling(false);
      }
      return;
    }

    setIsAutoFilling(true);
    try {
      const profile = await getStudentProfile();
      const { resumePatch, sectionsPopulated, missingSections } = mapProfileToResume(profile);
      applyProfilePatch(resumePatch);
      setAutoFillResult({ sectionsPopulated, missingSections });
      setShowAutoFillBanner(true);
      if (sectionsPopulated.length > 0) {
        toast.success(`Profile imported! ${sectionsPopulated.length} sections populated.`, 'Auto-Fill Complete');
      } else {
        toast.warning('Profile appears empty. Please fill in your profile first.', 'No Data Found');
      }
    } catch (err) {
      toast.error(err.message || 'Could not load profile data. Make sure you are logged in.');
    } finally {
      setIsAutoFilling(false);
    }
  };

  if (loading) {
    return (
      <div className="py-24 flex flex-col items-center justify-center">
        <LoadingSpinner size="xl" message="Preparing resume editor..." />
      </div>
    );
  }

  const sections = [
    { id: 'personal', label: 'Personal Info', icon: User },
    { id: 'summary', label: 'Objective', icon: Sparkles },
    { id: 'education', label: 'Education', icon: GraduationCap, count: resume.education?.length },
    { id: 'skills', label: 'Skills', icon: Code2 },
    { id: 'projects', label: 'Projects', icon: FolderGit2, count: resume.projects?.length },
    { id: 'experience', label: 'Experience', icon: Briefcase, count: resume.experience?.length },
    { id: 'certs', label: 'Certifications', icon: Award, count: resume.certifications?.length },
  ];

  return (
    <div className="space-y-5 animate-fade-in max-w-[1600px] mx-auto">
      {/* Top Navigation & Action Header */}
      <div className="flex flex-col lg:flex-row lg:items-center justify-between gap-4 p-4 md:p-5 bg-white rounded-2xl border border-navy-100 shadow-soft no-print">
        <div className="flex items-center gap-3">
          <Link
            to="/cv-builder"
            className="p-2 text-navy-400 hover:text-navy-700 hover:bg-navy-50 rounded-xl transition-colors"
          >
            <ArrowLeft className="w-5 h-5" />
          </Link>
          <img
            src="/assets/studysync-logo.png"
            alt="StudySync Logo"
            className="h-8 w-auto object-contain shrink-0"
            onError={(e) => {
              e.target.style.display = 'none';
            }}
          />
          <div className="flex-1 min-w-0">
            <input
              type="text"
              value={resume.title}
              onChange={(e) => setResume((prev) => ({ ...prev, title: e.target.value }))}
              placeholder="Resume Title"
              className="text-base md:text-lg font-bold text-navy-900 bg-transparent border-b border-transparent hover:border-navy-200 focus:border-primary-500 focus:outline-none w-full max-w-sm truncate"
            />
            <p className="text-xs text-navy-500">
              Live Interactive Editor • Changes auto-format in real time
            </p>
          </div>
        </div>

        {/* Template Selectors & Top Action Buttons */}
        <div className="flex flex-wrap items-center gap-2.5">
          {/* Template Switcher Pills */}
          <div className="flex items-center gap-1 p-1 bg-navy-50/80 rounded-xl border border-navy-100 text-xs">
            {templates.map((tmpl) => (
              <button
                key={tmpl.id}
                type="button"
                onClick={() => handleTemplateChange(tmpl.id)}
                className={`px-2.5 py-1.5 rounded-lg font-semibold transition-all ${
                  resume.templateId === tmpl.id
                    ? 'bg-white text-navy-900 shadow-sm'
                    : 'text-navy-500 hover:text-navy-800'
                }`}
              >
                {tmpl.name}
              </button>
            ))}
          </div>

          {/* Mobile View Toggle */}
          <div className="flex lg:hidden items-center p-1 bg-navy-100 rounded-xl">
            <button
              type="button"
              onClick={() => setMobileView('editor')}
              className={`px-3 py-1.5 text-xs font-bold rounded-lg transition-colors ${
                mobileView === 'editor' ? 'bg-white text-primary-700 shadow-sm' : 'text-navy-600'
              }`}
            >
              Editor
            </button>
            <button
              type="button"
              onClick={() => setMobileView('preview')}
              className={`px-3 py-1.5 text-xs font-bold rounded-lg transition-colors ${
                mobileView === 'preview' ? 'bg-white text-primary-700 shadow-sm' : 'text-navy-600'
              }`}
            >
              Live Preview
            </button>
          </div>

          <Button
            variant="outline"
            size="sm"
            onClick={handleExportPDF}
            icon={Printer}
            disabled={isSaving || isExporting}
          >
            {isExporting ? 'Exporting...' : 'Export PDF'}
          </Button>

          {!isNew && (
            <Link to={`/cv-builder/${resume.id}/preview`}>
              <Button variant="outline" size="sm" icon={Eye}>
                Full Preview
              </Button>
            </Link>
          )}

          <Button
            variant="primary"
            size="sm"
            onClick={() => handleSave(true)}
            disabled={isSaving}
            icon={Save}
          >
            {isSaving ? 'Saving...' : 'Save Draft'}
          </Button>
        </div>
      </div>

      {/* ── Auto-Fill Banner ── */}
      <div className="bg-gradient-to-r from-primary-50 to-secondary-50 border border-primary-200 rounded-2xl p-4 flex flex-col sm:flex-row items-start sm:items-center justify-between gap-3 no-print">
        <div className="flex items-start gap-3">
          <div className="bg-primary-600 rounded-xl p-2 shrink-0">
            <Sparkles className="w-4 h-4 text-white" />
          </div>
          <div>
            <p className="text-sm font-bold text-navy-900">Auto-Fill from My Profile</p>
            <p className="text-xs text-navy-500 mt-0.5">Import your saved profile data — personal info, education, skills, projects, experience, certifications, and achievements — with one click.</p>
          </div>
        </div>
        <div className="flex items-center gap-2 shrink-0">
          <Button
            variant="primary"
            size="sm"
            onClick={() => handleAutoFillFromProfile()}
            disabled={isAutoFilling}
          >
            {isAutoFilling ? (
              <span className="flex items-center gap-1.5"><RefreshCw className="w-3.5 h-3.5 animate-spin" />Importing...</span>
            ) : (
              <span className="flex items-center gap-1.5"><Sparkles className="w-3.5 h-3.5" />Auto-Fill from Profile</span>
            )}
          </Button>
          <Button
            variant="outline"
            size="sm"
            onClick={() => handleAutoFillFromProfile(true)}
            disabled={isAutoFilling}
          >
            <RefreshCw className="w-3.5 h-3.5" />
          </Button>
        </div>
      </div>

      {/* Auto-Fill Result Banner */}
      {showAutoFillBanner && autoFillResult && (
        <div className={`rounded-2xl border p-4 flex items-start justify-between gap-3 no-print ${autoFillResult.sectionsPopulated.length > 0 ? 'bg-green-50 border-green-200' : 'bg-amber-50 border-amber-200'}`}>
          <div className="flex items-start gap-3">
            {autoFillResult.sectionsPopulated.length > 0 ? (
              <CheckCircle2 className="w-5 h-5 text-green-600 shrink-0 mt-0.5" />
            ) : (
              <AlertCircle className="w-5 h-5 text-amber-600 shrink-0 mt-0.5" />
            )}
            <div>
              <p className={`text-sm font-bold ${autoFillResult.sectionsPopulated.length > 0 ? 'text-green-900' : 'text-amber-900'}`}>
                {autoFillResult.sectionsPopulated.length > 0
                  ? `Profile information imported successfully. ${autoFillResult.sectionsPopulated.length} sections populated.`
                  : 'No profile data found.'}
              </p>
              {autoFillResult.sectionsPopulated.length > 0 && (
                <p className="text-xs text-green-700 mt-0.5">Populated: {autoFillResult.sectionsPopulated.join(' · ')}</p>
              )}
              {autoFillResult.missingSections.length > 0 && (
                <p className="text-xs text-amber-700 mt-0.5">
                  Missing from profile: {autoFillResult.missingSections.join(' · ')}.{' '}
                  <a href="/profile" className="underline font-semibold">Update your profile →</a>
                </p>
              )}
            </div>
          </div>
          <button type="button" onClick={() => setShowAutoFillBanner(false)} className="text-navy-400 hover:text-navy-700">
            <span className="sr-only">Dismiss</span>✕
          </button>
        </div>
      )}

      {/* Main Split Layout: Form Panel (6 cols) + Live Preview (6 cols) */}
      <div className="grid grid-cols-1 lg:grid-cols-12 gap-6 items-start">
        {/* LEFT COLUMN: Section Form Tabs & Content */}
        <div
          className={`lg:col-span-6 space-y-4 no-print ${
            mobileView === 'preview' ? 'hidden lg:block' : 'block'
          }`}
        >
          {/* Section Navigation Tabs */}
          <div className="flex items-center gap-1 overflow-x-auto pb-1 scrollbar-none">
            {sections.map((sec) => {
              const Icon = sec.icon;
              const isActive = activeTab === sec.id;
              return (
                <button
                  key={sec.id}
                  type="button"
                  onClick={() => setActiveTab(sec.id)}
                  className={`flex items-center gap-1.5 px-3 py-2 rounded-xl text-xs font-bold whitespace-nowrap transition-all ${
                    isActive
                      ? 'bg-primary-600 text-white shadow-soft'
                      : 'bg-white text-navy-600 hover:bg-navy-50 border border-navy-100'
                  }`}
                >
                  <Icon className="w-3.5 h-3.5" />
                  <span>{sec.label}</span>
                  {sec.count !== undefined && sec.count > 0 && (
                    <span
                      className={`px-1.5 py-0.2 rounded-full text-[10px] ${
                        isActive ? 'bg-white/20 text-white' : 'bg-navy-100 text-navy-700'
                      }`}
                    >
                      {sec.count}
                    </span>
                  )}
                </button>
              );
            })}
          </div>

          {/* TAB 1: Personal Information */}
          {activeTab === 'personal' && (
            <Card className="p-5 md:p-6 space-y-4 border border-navy-100 shadow-card">
              <div className="border-b border-navy-100 pb-3">
                <h3 className="text-base font-bold text-navy-900">Personal Information</h3>
                <p className="text-xs text-navy-500">
                  Your full name, current or target professional role, and direct contact avenues.
                </p>
              </div>

              <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                <Input
                  label="Full Name *"
                  value={resume.personalInfo.fullName}
                  onChange={(e) => handlePersonalInfoChange('fullName', e.target.value)}
                  placeholder="e.g. Riya Shrivastava"
                  error={errors.fullName}
                />

                <Input
                  label="Target Job Title / Field"
                  value={resume.personalInfo.title}
                  onChange={(e) => handlePersonalInfoChange('title', e.target.value)}
                  placeholder="e.g. Software Engineer Intern"
                />

                <Input
                  label="Email Address *"
                  type="email"
                  value={resume.personalInfo.email}
                  onChange={(e) => handlePersonalInfoChange('email', e.target.value)}
                  placeholder="e.g. riya@studysync.edu"
                  error={errors.email}
                />

                <Input
                  label="Phone Number"
                  value={resume.personalInfo.phone}
                  onChange={(e) => handlePersonalInfoChange('phone', e.target.value)}
                  placeholder="e.g. +91 98765 43210"
                />

                <Input
                  label="Location (City, Country)"
                  value={resume.personalInfo.location}
                  onChange={(e) => handlePersonalInfoChange('location', e.target.value)}
                  placeholder="e.g. Pune, India"
                />

                <Input
                  label="LinkedIn Profile URL"
                  value={resume.personalInfo.linkedin}
                  onChange={(e) => handlePersonalInfoChange('linkedin', e.target.value)}
                  placeholder="https://linkedin.com/in/username"
                />

                <Input
                  label="GitHub Profile URL"
                  value={resume.personalInfo.github}
                  onChange={(e) => handlePersonalInfoChange('github', e.target.value)}
                  placeholder="https://github.com/username"
                />

                <Input
                  label="Personal Portfolio / Website"
                  value={resume.personalInfo.website}
                  onChange={(e) => handlePersonalInfoChange('website', e.target.value)}
                  placeholder="https://yourportfolio.dev"
                />
              </div>
            </Card>
          )}

          {/* TAB 2: Career Objective / Summary */}
          {activeTab === 'summary' && (
            <Card className="p-5 md:p-6 space-y-4 border border-navy-100 shadow-card">
              <div className="border-b border-navy-100 pb-3">
                <h3 className="text-base font-bold text-navy-900">Career Objective & Summary</h3>
                <p className="text-xs text-navy-500">
                  Concise 2–4 sentences describing your academic focus, technical strengths, and professional ambitions.
                </p>
              </div>

              <div>
                <label className="block text-xs font-semibold text-navy-700 mb-1.5">
                  Professional Summary
                </label>
                <textarea
                  rows={6}
                  value={resume.summary}
                  onChange={(e) => setResume((prev) => ({ ...prev, summary: e.target.value }))}
                  placeholder="Detail-oriented Computer Science undergraduate with hands-on expertise in Java Spring Boot, React, and MySQL..."
                  className="w-full text-xs p-3 rounded-xl border border-navy-200 focus:outline-none focus:ring-2 focus:ring-primary-500 focus:border-transparent leading-relaxed"
                />
              </div>
            </Card>
          )}

          {/* TAB 3: Education */}
          {activeTab === 'education' && (
            <div className="space-y-4">
              <div className="flex items-center justify-between">
                <div>
                  <h3 className="text-base font-bold text-navy-900">Academic Background</h3>
                  <p className="text-xs text-navy-500">
                    Degrees, diplomas, coursework, and current CGPA / grade scores.
                  </p>
                </div>
                <Button variant="outline" size="sm" icon={Plus} onClick={handleAddEducation}>
                  Add Degree
                </Button>
              </div>

              {resume.education.map((edu, idx) => (
                <Card key={edu.id || idx} className="p-4 md:p-5 space-y-3 border border-navy-100">
                  <div className="flex items-center justify-between pb-2 border-b border-navy-100">
                    <span className="text-xs font-bold text-navy-700">Education #{idx + 1}</span>
                    <button
                      type="button"
                      onClick={() => handleRemoveEducation(idx)}
                      className="text-xs text-rose-500 hover:text-rose-700 flex items-center gap-1 font-semibold"
                    >
                      <Trash2 className="w-3.5 h-3.5" /> Remove
                    </button>
                  </div>

                  <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
                    <Input
                      label="Degree / Major"
                      value={edu.degree}
                      onChange={(e) => handleUpdateEducation(idx, 'degree', e.target.value)}
                      placeholder="e.g. B.Tech in Computer Science"
                    />
                    <Input
                      label="Institution / University"
                      value={edu.institution}
                      onChange={(e) => handleUpdateEducation(idx, 'institution', e.target.value)}
                      placeholder="e.g. National Institute of Technology"
                    />
                    <Input
                      label="Start Date"
                      value={edu.startDate}
                      onChange={(e) => handleUpdateEducation(idx, 'startDate', e.target.value)}
                      placeholder="e.g. Aug 2022"
                    />
                    <Input
                      label="End Date / Expected"
                      value={edu.endDate}
                      onChange={(e) => handleUpdateEducation(idx, 'endDate', e.target.value)}
                      placeholder="e.g. May 2026"
                    />
                    <Input
                      label="Location"
                      value={edu.location}
                      onChange={(e) => handleUpdateEducation(idx, 'location', e.target.value)}
                      placeholder="e.g. Pune, India"
                    />
                    <Input
                      label="GPA / Grade"
                      value={edu.gpa}
                      onChange={(e) => handleUpdateEducation(idx, 'gpa', e.target.value)}
                      placeholder="e.g. 8.9 / 10.0 CGPA"
                    />
                  </div>

                  <div>
                    <label className="block text-[11px] font-semibold text-navy-700 mb-1">
                      Relevant Coursework & Honors
                    </label>
                    <textarea
                      rows={2}
                      value={edu.highlights}
                      onChange={(e) => handleUpdateEducation(idx, 'highlights', e.target.value)}
                      placeholder="e.g. Data Structures, Database Systems, Computer Networks..."
                      className="w-full text-xs p-2.5 rounded-xl border border-navy-200 focus:outline-none focus:ring-1 focus:ring-primary-500 leading-relaxed"
                    />
                  </div>
                </Card>
              ))}
            </div>
          )}

          {/* TAB 4: Technical & Soft Skills */}
          {activeTab === 'skills' && (
            <Card className="p-5 md:p-6 space-y-4 border border-navy-100 shadow-card">
              <div className="border-b border-navy-100 pb-3">
                <h3 className="text-base font-bold text-navy-900">Technical & Soft Skills</h3>
                <p className="text-xs text-navy-500">
                  Enter items as comma-separated values (e.g. Java, Python, React).
                </p>
              </div>

              <div className="space-y-4">
                <div>
                  <label className="block text-xs font-semibold text-navy-700 mb-1">
                    Programming Languages
                  </label>
                  <input
                    type="text"
                    value={(resume.technicalSkills?.languages || []).join(', ')}
                    onChange={(e) => handleSkillsChange('languages', e.target.value)}
                    placeholder="Java, JavaScript, Python, C++, SQL"
                    className="w-full text-xs p-2.5 rounded-xl border border-navy-200 focus:outline-none focus:ring-2 focus:ring-primary-500"
                  />
                </div>

                <div>
                  <label className="block text-xs font-semibold text-navy-700 mb-1">
                    Frameworks & Libraries
                  </label>
                  <input
                    type="text"
                    value={(resume.technicalSkills?.frameworks || []).join(', ')}
                    onChange={(e) => handleSkillsChange('frameworks', e.target.value)}
                    placeholder="React, Spring Boot, Node.js, Express, Tailwind CSS"
                    className="w-full text-xs p-2.5 rounded-xl border border-navy-200 focus:outline-none focus:ring-2 focus:ring-primary-500"
                  />
                </div>

                <div>
                  <label className="block text-xs font-semibold text-navy-700 mb-1">
                    Developer Tools & Platforms
                  </label>
                  <input
                    type="text"
                    value={(resume.technicalSkills?.developerTools || []).join(', ')}
                    onChange={(e) => handleSkillsChange('developerTools', e.target.value)}
                    placeholder="Git, GitHub, Docker, Postman, Vite, VS Code, Maven"
                    className="w-full text-xs p-2.5 rounded-xl border border-navy-200 focus:outline-none focus:ring-2 focus:ring-primary-500"
                  />
                </div>

                <div>
                  <label className="block text-xs font-semibold text-navy-700 mb-1">
                    Databases & Storage
                  </label>
                  <input
                    type="text"
                    value={(resume.technicalSkills?.databases || []).join(', ')}
                    onChange={(e) => handleSkillsChange('databases', e.target.value)}
                    placeholder="MySQL, PostgreSQL, MongoDB, Redis"
                    className="w-full text-xs p-2.5 rounded-xl border border-navy-200 focus:outline-none focus:ring-2 focus:ring-primary-500"
                  />
                </div>

                <div className="pt-2 border-t border-navy-100">
                  <label className="block text-xs font-semibold text-navy-700 mb-1">
                    Soft & Collaborative Skills
                  </label>
                  <input
                    type="text"
                    value={(resume.softSkills || []).join(', ')}
                    onChange={(e) => handleSoftSkillsChange(e.target.value)}
                    placeholder="Problem Solving, Team Leadership, Agile Collaboration, Communication"
                    className="w-full text-xs p-2.5 rounded-xl border border-navy-200 focus:outline-none focus:ring-2 focus:ring-primary-500"
                  />
                </div>
              </div>
            </Card>
          )}

          {/* TAB 5: Projects */}
          {activeTab === 'projects' && (
            <div className="space-y-4">
              <div className="flex items-center justify-between">
                <div>
                  <h3 className="text-base font-bold text-navy-900">Capstone & Side Projects</h3>
                  <p className="text-xs text-navy-500">
                    Highlight your software architectures, algorithms, and practical achievements.
                  </p>
                </div>
                <Button variant="outline" size="sm" icon={Plus} onClick={handleAddProject}>
                  Add Project
                </Button>
              </div>

              {resume.projects.map((proj, pIdx) => (
                <Card key={proj.id || pIdx} className="p-4 md:p-5 space-y-3 border border-navy-100">
                  <div className="flex items-center justify-between pb-2 border-b border-navy-100">
                    <span className="text-xs font-bold text-navy-700">Project #{pIdx + 1}</span>
                    <button
                      type="button"
                      onClick={() => handleRemoveProject(pIdx)}
                      className="text-xs text-rose-500 hover:text-rose-700 flex items-center gap-1 font-semibold"
                    >
                      <Trash2 className="w-3.5 h-3.5" /> Remove
                    </button>
                  </div>

                  <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
                    <Input
                      label="Project Title"
                      value={proj.title}
                      onChange={(e) => handleUpdateProject(pIdx, 'title', e.target.value)}
                      placeholder="e.g. StudySync Productivity Suite"
                    />
                    <Input
                      label="Tech Stack"
                      value={proj.techStack}
                      onChange={(e) => handleUpdateProject(pIdx, 'techStack', e.target.value)}
                      placeholder="e.g. React, Spring Boot, MySQL"
                    />
                    <Input
                      label="Project / GitHub Link"
                      value={proj.link}
                      onChange={(e) => handleUpdateProject(pIdx, 'link', e.target.value)}
                      placeholder="https://github.com/..."
                    />
                    <Input
                      label="Timeline"
                      value={proj.startDate}
                      onChange={(e) => handleUpdateProject(pIdx, 'startDate', e.target.value)}
                      placeholder="e.g. Jan 2026 – Present"
                    />
                  </div>

                  {/* Bullet points */}
                  <div className="space-y-2 pt-2">
                    <div className="flex items-center justify-between">
                      <span className="text-[11px] font-bold text-navy-700">
                        Bullet Points (Action & Impact)
                      </span>
                      <button
                        type="button"
                        onClick={() => handleAddProjectBullet(pIdx)}
                        className="text-[11px] text-primary-600 hover:underline font-semibold flex items-center gap-1"
                      >
                        <Plus className="w-3 h-3" /> Add Bullet
                      </button>
                    </div>

                    {(proj.bullets || []).map((bullet, bIdx) => (
                      <div key={bIdx} className="flex items-center gap-2">
                        <input
                          type="text"
                          value={bullet}
                          onChange={(e) => handleProjectBulletChange(pIdx, bIdx, e.target.value)}
                          placeholder="e.g. Built REST APIs in Spring Boot with transactional JPA boundaries..."
                          className="flex-1 text-xs p-2 rounded-lg border border-navy-200 focus:outline-none focus:ring-1 focus:ring-primary-500"
                        />
                        {proj.bullets.length > 1 && (
                          <button
                            type="button"
                            onClick={() => handleRemoveProjectBullet(pIdx, bIdx)}
                            className="p-1.5 text-navy-400 hover:text-rose-500 rounded"
                          >
                            <Trash2 className="w-3.5 h-3.5" />
                          </button>
                        )}
                      </div>
                    ))}
                  </div>
                </Card>
              ))}
            </div>
          )}

          {/* TAB 6: Experience & Internships */}
          {activeTab === 'experience' && (
            <div className="space-y-4">
              <div className="flex items-center justify-between">
                <div>
                  <h3 className="text-base font-bold text-navy-900">Work Experience & Internships</h3>
                  <p className="text-xs text-navy-500">
                    Industrial internships, research assistantships, or student mentorship roles.
                  </p>
                </div>
                <Button variant="outline" size="sm" icon={Plus} onClick={handleAddExperience}>
                  Add Position
                </Button>
              </div>

              {resume.experience.length === 0 ? (
                <div className="p-8 text-center bg-white rounded-2xl border border-dashed border-navy-200">
                  <Briefcase className="w-8 h-8 text-navy-300 mx-auto mb-2" />
                  <p className="text-xs text-navy-500">
                    No work experience added yet. If you are a fresher, focus heavily on your Projects and Coursework tabs!
                  </p>
                  <Button
                    variant="outline"
                    size="sm"
                    className="mt-3"
                    icon={Plus}
                    onClick={handleAddExperience}
                  >
                    Add Internship / Role
                  </Button>
                </div>
              ) : (
                resume.experience.map((exp, eIdx) => (
                  <Card key={exp.id || eIdx} className="p-4 md:p-5 space-y-3 border border-navy-100">
                    <div className="flex items-center justify-between pb-2 border-b border-navy-100">
                      <span className="text-xs font-bold text-navy-700">Position #{eIdx + 1}</span>
                      <button
                        type="button"
                        onClick={() => handleRemoveExperience(eIdx)}
                        className="text-xs text-rose-500 hover:text-rose-700 flex items-center gap-1 font-semibold"
                      >
                        <Trash2 className="w-3.5 h-3.5" /> Remove
                      </button>
                    </div>

                    <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
                      <Input
                        label="Job Role / Title"
                        value={exp.role}
                        onChange={(e) => handleUpdateExperience(eIdx, 'role', e.target.value)}
                        placeholder="e.g. Software Engineering Intern"
                      />
                      <Input
                        label="Company / Organization"
                        value={exp.company}
                        onChange={(e) => handleUpdateExperience(eIdx, 'company', e.target.value)}
                        placeholder="e.g. TechVanguard Solutions"
                      />
                      <Input
                        label="Start Date"
                        value={exp.startDate}
                        onChange={(e) => handleUpdateExperience(eIdx, 'startDate', e.target.value)}
                        placeholder="e.g. Jun 2025"
                      />
                      <Input
                        label="End Date"
                        value={exp.endDate}
                        onChange={(e) => handleUpdateExperience(eIdx, 'endDate', e.target.value)}
                        placeholder="e.g. Aug 2025"
                        disabled={exp.current}
                      />
                      <Input
                        label="Location"
                        value={exp.location}
                        onChange={(e) => handleUpdateExperience(eIdx, 'location', e.target.value)}
                        placeholder="e.g. Bengaluru, India"
                      />
                      <div className="flex items-center gap-2 pt-6">
                        <input
                          type="checkbox"
                          id={`current-${eIdx}`}
                          checked={exp.current}
                          onChange={(e) => handleUpdateExperience(eIdx, 'current', e.target.checked)}
                          className="rounded text-primary-600 focus:ring-primary-500"
                        />
                        <label htmlFor={`current-${eIdx}`} className="text-xs font-medium text-navy-700 select-none">
                          I currently work here
                        </label>
                      </div>
                    </div>

                    {/* Bullet points */}
                    <div className="space-y-2 pt-2">
                      <div className="flex items-center justify-between">
                        <span className="text-[11px] font-bold text-navy-700">
                          Responsibilities & Key Results
                        </span>
                        <button
                          type="button"
                          onClick={() => handleAddExperienceBullet(eIdx)}
                          className="text-[11px] text-primary-600 hover:underline font-semibold flex items-center gap-1"
                        >
                          <Plus className="w-3 h-3" /> Add Bullet
                        </button>
                      </div>

                      {(exp.bullets || []).map((bullet, bIdx) => (
                        <div key={bIdx} className="flex items-center gap-2">
                          <input
                            type="text"
                            value={bullet}
                            onChange={(e) => handleExperienceBulletChange(eIdx, bIdx, e.target.value)}
                            placeholder="e.g. Developed Spring Boot microservices achieving 88% test coverage..."
                            className="flex-1 text-xs p-2 rounded-lg border border-navy-200 focus:outline-none focus:ring-1 focus:ring-primary-500"
                          />
                          {exp.bullets.length > 1 && (
                            <button
                              type="button"
                              onClick={() => handleRemoveExperienceBullet(eIdx, bIdx)}
                              className="p-1.5 text-navy-400 hover:text-rose-500 rounded"
                            >
                              <Trash2 className="w-3.5 h-3.5" />
                            </button>
                          )}
                        </div>
                      ))}
                    </div>
                  </Card>
                ))
              )}
            </div>
          )}

          {/* TAB 7: Certifications & Honors */}
          {activeTab === 'certs' && (
            <Card className="p-5 md:p-6 space-y-5 border border-navy-100 shadow-card">
              <div className="border-b border-navy-100 pb-3">
                <h3 className="text-base font-bold text-navy-900">Certifications & Honors</h3>
                <p className="text-xs text-navy-500">
                  Verified technical credentials, competitive hackathon prizes, and academic awards.
                </p>
              </div>

              {/* Certifications List */}
              <div className="space-y-3">
                <div className="flex items-center justify-between">
                  <span className="text-xs font-bold text-navy-800">Certifications</span>
                  <button
                    type="button"
                    onClick={handleAddCertification}
                    className="text-xs text-primary-600 hover:underline font-semibold flex items-center gap-1"
                  >
                    <Plus className="w-3.5 h-3.5" /> Add Certificate
                  </button>
                </div>

                {resume.certifications.map((cert, cIdx) => (
                  <div key={cert.id || cIdx} className="p-3 bg-navy-50/50 rounded-xl border border-navy-100 space-y-2">
                    <div className="flex items-center justify-between">
                      <span className="text-[11px] font-bold text-navy-700">Certificate #{cIdx + 1}</span>
                      <button
                        type="button"
                        onClick={() => handleRemoveCertification(cIdx)}
                        className="text-[11px] text-rose-500 hover:text-rose-700 font-semibold flex items-center gap-0.5"
                      >
                        <Trash2 className="w-3 h-3" /> Remove
                      </button>
                    </div>
                    <div className="grid grid-cols-1 sm:grid-cols-3 gap-2">
                      <input
                        type="text"
                        value={cert.name}
                        onChange={(e) => handleUpdateCertification(cIdx, 'name', e.target.value)}
                        placeholder="Certificate Title"
                        className="text-xs p-2 rounded-lg border border-navy-200 focus:outline-none focus:ring-1 focus:ring-primary-500"
                      />
                      <input
                        type="text"
                        value={cert.issuer}
                        onChange={(e) => handleUpdateCertification(cIdx, 'issuer', e.target.value)}
                        placeholder="Issuing Body (e.g. Oracle)"
                        className="text-xs p-2 rounded-lg border border-navy-200 focus:outline-none focus:ring-1 focus:ring-primary-500"
                      />
                      <input
                        type="text"
                        value={cert.date}
                        onChange={(e) => handleUpdateCertification(cIdx, 'date', e.target.value)}
                        placeholder="Date (e.g. Jul 2024)"
                        className="text-xs p-2 rounded-lg border border-navy-200 focus:outline-none focus:ring-1 focus:ring-primary-500"
                      />
                    </div>
                  </div>
                ))}
              </div>

              {/* Achievements (Multi-line text area) */}
              <div className="pt-3 border-t border-navy-100">
                <label className="block text-xs font-semibold text-navy-800 mb-1">
                  Honors, Hackathons & Academic Achievements (One per line)
                </label>
                <textarea
                  rows={4}
                  value={(resume.achievements || []).join('\n')}
                  onChange={(e) => handleAchievementsChange(e.target.value)}
                  placeholder="Winner (1st Place) — Inter-College Hackathon 2024&#10;Ranked Top 5% in Collegiate Coding Challenge"
                  className="w-full text-xs p-3 rounded-xl border border-navy-200 focus:outline-none focus:ring-2 focus:ring-primary-500 leading-relaxed"
                />
              </div>
            </Card>
          )}
        </div>

        {/* RIGHT COLUMN: Real-Time Live Preview (6 cols) */}
        <div
          className={`lg:col-span-6 sticky top-20 ${
            mobileView === 'editor' ? 'hidden lg:block' : 'block'
          }`}
        >
          <div className="bg-navy-900/5 p-3 rounded-2xl border border-navy-200/60 flex items-center justify-between mb-3 text-xs">
            <span className="font-bold text-navy-800 flex items-center gap-1.5">
              <Sparkles className="w-4 h-4 text-primary-600" />
              Live Interactive Preview
            </span>
            <span className="text-[11px] text-navy-500">
              Template: <strong className="text-navy-800 capitalize">{resume.templateId.replace('-', ' ')}</strong>
            </span>
          </div>

          {/* Actual live sheet container with subtle drop-shadow */}
          <div className="overflow-y-auto max-h-[calc(100vh-140px)] rounded-2xl border border-navy-200/80 shadow-2xl bg-navy-100/30 p-2 sm:p-4">
            <ResumePreview resume={resume} />
          </div>
        </div>
      </div>
    </div>
  );
};

export default CVEditorPage;
