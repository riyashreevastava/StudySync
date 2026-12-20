import React, { useState, useEffect } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import {
  FileText,
  Plus,
  Copy,
  Trash2,
  Edit3,
  Eye,
  Download,
  Sparkles,
  Calendar,
  Layers,
  GraduationCap,
  Briefcase,
  CheckCircle2,
  AlertCircle,
  ExternalLink
} from 'lucide-react';
import { Card, CardHeader, CardTitle, CardContent, CardFooter } from '../../components/ui/Card';
import Button from '../../components/ui/Button';
import Badge from '../../components/ui/Badge';
import EmptyState from '../../components/ui/EmptyState';
import LoadingSpinner from '../../components/ui/LoadingSpinner';
import ConfirmDialog from '../../components/ui/ConfirmDialog';
import Modal from '../../components/ui/Modal';
import { useToast } from '../../context/ToastContext';
import { getResumes, deleteResume, duplicateResume, getTemplates } from '../../services/cvService';

export const CVBuilderPage = () => {
  const navigate = useNavigate();
  const toast = useToast();

  const [resumes, setResumes] = useState([]);
  const [loading, setLoading] = useState(true);
  const [loadError, setLoadError] = useState('');
  const [deleteTargetId, setDeleteTargetId] = useState(null);
  const [isDeleting, setIsDeleting] = useState(false);
  const [isNewModalOpen, setIsNewModalOpen] = useState(false);
  const [selectedTemplate, setSelectedTemplate] = useState('modern-blue');

  const templates = getTemplates();

  const loadResumes = async () => {
    try {
      setLoading(true);
      setLoadError('');
      const data = await getResumes();
      setResumes(data || []);
    } catch (err) {
      setLoadError(err.message || 'Could not load your saved resumes.');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadResumes();
  }, []);

  const handleDuplicate = async (id, title) => {
    try {
      const cloned = await duplicateResume(id);
      toast.success(`"${title}" duplicated successfully!`, 'Resume Cloned');
      await loadResumes();
    } catch (err) {
      toast.error(err.message || 'Failed to duplicate resume.');
    }
  };

  const handleDeleteConfirm = async () => {
    if (!deleteTargetId) return;
    setIsDeleting(true);
    try {
      await deleteResume(deleteTargetId);
      toast.success('Resume deleted successfully.');
      setDeleteTargetId(null);
      await loadResumes();
    } catch (err) {
      toast.error(err.message || 'Failed to delete resume.');
    } finally {
      setIsDeleting(false);
    }
  };

  const handleStartNew = () => {
    setIsNewModalOpen(false);
    navigate(`/cv-builder/new?template=${selectedTemplate}`);
  };

  const templateVariantMap = {
    'modern-blue': 'primary',
    'minimal-professional': 'neutral',
    'student-fresher': 'secondary',
  };

  return (
    <div className="space-y-6 md:space-y-8 animate-fade-in max-w-7xl mx-auto">
      {/* Page Header with StudySync Logo */}
      <div className="flex flex-col md:flex-row md:items-center justify-between gap-4">
        <div>
          <div className="flex items-center gap-3">
            <img
              src="/assets/studysync-logo.png"
              alt="StudySync Logo"
              className="h-8 sm:h-9 w-auto object-contain shrink-0"
              onError={(e) => {
                e.target.style.display = 'none';
              }}
            />
            <div>
              <div className="flex items-center gap-2">
                <h1 className="text-2xl md:text-3xl font-extrabold text-navy-900 tracking-tight">
                  CV Builder
                </h1>
                <Badge variant="primary" size="sm">
                  ATS-Friendly
                </Badge>
              </div>
              <p className="text-xs md:text-sm text-navy-500 mt-0.5">
                Craft, tailor, and export job-winning academic & student resumes with live preview.
              </p>
            </div>
          </div>
        </div>

        {/* Action Header Button */}
        <div className="flex items-center gap-3">
          <Button
            variant="primary"
            icon={Plus}
            onClick={() => setIsNewModalOpen(true)}
            className="shadow-sm"
          >
            Create Resume
          </Button>
        </div>
      </div>

      {/* Quick Info & Tips Banner */}
      <div className="p-4 md:p-5 rounded-2xl bg-gradient-to-r from-primary-50 via-white to-secondary-50 border border-primary-100 flex flex-col sm:flex-row items-start sm:items-center justify-between gap-4 shadow-soft">
        <div className="flex items-center gap-3">
          <div className="w-9 h-9 rounded-xl bg-primary-100/70 text-primary-700 flex items-center justify-center shrink-0">
            <Sparkles className="w-5 h-5" />
          </div>
          <div>
            <h4 className="text-xs md:text-sm font-bold text-navy-900">
              Campus Placement & Internship Ready
            </h4>
            <p className="text-xs text-navy-600 mt-0.5">
              Choose from Modern Blue, Minimal Professional, and Student Fresher templates designed for applicant tracking systems.
            </p>
          </div>
        </div>

        <div className="flex items-center gap-2 shrink-0">
          <span className="text-xs text-navy-500 font-medium">3 Curated Templates</span>
        </div>
      </div>

      {/* Main Content: List of Resumes */}
      {loading ? (
        <div className="py-24 flex flex-col items-center justify-center">
          <LoadingSpinner size="xl" message="Loading your resume portfolio..." />
        </div>
      ) : loadError ? (
        <Card className="p-8 text-center"><p role="alert" className="text-sm text-rose-600">{loadError}</p><Button className="mt-4" variant="outline" onClick={loadResumes}>Try again</Button></Card>
      ) : resumes.length === 0 ? (
        <EmptyState
          icon={FileText}
          title="No resumes created yet"
          description="Start building your first professional resume for internships, graduate applications, or campus placements."
          actionText="Create New Resume"
          onAction={() => setIsNewModalOpen(true)}
        />
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-5">
          {resumes.map((cv) => {
            const templateMeta = templates.find((t) => t.id === cv.templateId) || templates[0];
            const updatedDate = new Date(cv.updatedAt).toLocaleDateString('en-US', {
              month: 'short',
              day: 'numeric',
              year: 'numeric',
            });

            return (
              <Card
                key={cv.id}
                hover
                className="flex flex-col justify-between overflow-hidden border border-navy-100/80 shadow-soft group"
              >
                <div className="p-5 md:p-6">
                  {/* Badge & Template Type */}
                  <div className="flex items-center justify-between gap-2 mb-3">
                    <Badge variant={templateVariantMap[cv.templateId] || 'primary'} size="sm">
                      {templateMeta.name}
                    </Badge>
                    <span className="text-[11px] text-navy-400 font-medium flex items-center gap-1">
                      <Calendar className="w-3 h-3" /> {updatedDate}
                    </span>
                  </div>

                  {/* Title & Target Role */}
                  <h3 className="text-base font-bold text-navy-900 group-hover:text-primary-600 transition-colors line-clamp-1">
                    {cv.title}
                  </h3>
                  <p className="text-xs font-semibold text-primary-600 mt-0.5 line-clamp-1">
                    {cv.targetRole || cv.personalInfo?.title || 'Target role not set'}
                  </p>

                  {/* Candidate Name & Location */}
                  <div className="mt-3 text-xs text-navy-600 space-y-1">
                    <p className="font-medium text-navy-800">
                      {cv.personalInfo?.fullName || 'Full Name'}
                    </p>
                    <p className="text-navy-500 text-[11px]">
                      {cv.personalInfo?.email || 'Email address not set'}
                    </p>
                  </div>

                  {/* Stats Pill Details */}
                  <div className="grid grid-cols-3 gap-2 mt-4 pt-3 border-t border-navy-100/80 text-[11px] text-navy-500 text-center">
                    <div>
                      <span className="block font-bold text-navy-900 text-xs">
                        {cv.education?.length || 0}
                      </span>
                      <span>Education</span>
                    </div>
                    <div>
                      <span className="block font-bold text-navy-900 text-xs">
                        {cv.projects?.length || 0}
                      </span>
                      <span>Projects</span>
                    </div>
                    <div>
                      <span className="block font-bold text-navy-900 text-xs">
                        {cv.experience?.length || 0}
                      </span>
                      <span>Experience</span>
                    </div>
                  </div>
                </div>

                {/* Card Action Footer */}
                <div className="p-4 bg-navy-50/50 border-t border-navy-100/80 flex items-center justify-between gap-2">
                  <div className="flex items-center gap-1.5">
                    <Link to={`/cv-builder/${cv.id}/edit`}>
                      <Button variant="primary" size="sm" icon={Edit3}>
                        Edit
                      </Button>
                    </Link>
                    <Link to={`/cv-builder/${cv.id}/preview`}>
                      <Button variant="outline" size="sm" icon={Eye}>
                        Preview
                      </Button>
                    </Link>
                  </div>

                  <div className="flex items-center gap-1">
                    <button
                      type="button"
                      title="Duplicate Resume"
                      onClick={() => handleDuplicate(cv.id, cv.title)}
                      className="p-2 text-navy-500 hover:text-navy-800 hover:bg-navy-100/80 rounded-xl transition-colors"
                    >
                      <Copy className="w-4 h-4" />
                    </button>
                    <button
                      type="button"
                      title="Delete Resume"
                      onClick={() => setDeleteTargetId(cv.id)}
                      className="p-2 text-navy-400 hover:text-rose-600 hover:bg-rose-50 rounded-xl transition-colors"
                    >
                      <Trash2 className="w-4 h-4" />
                    </button>
                  </div>
                </div>
              </Card>
            );
          })}
        </div>
      )}

      {/* Student CV Tips Section */}
      <Card className="p-6 md:p-8 border border-navy-100/80 bg-white">
        <div className="flex items-center gap-2 mb-4 pb-3 border-b border-navy-100/80">
          <GraduationCap className="w-5 h-5 text-primary-600" />
          <h3 className="text-base font-bold text-navy-900">
            StudySync Academic CV & ATS Optimization Guide
          </h3>
        </div>

        <div className="grid grid-cols-1 md:grid-cols-3 gap-5 text-xs text-navy-600">
          <div className="space-y-1.5 p-4 rounded-xl bg-navy-50/60 border border-navy-100/70">
            <div className="font-bold text-navy-900 flex items-center gap-1.5">
              <CheckCircle2 className="w-4 h-4 text-emerald-600" />
              Quantify Your Impact
            </div>
            <p className="leading-relaxed">
              Use bullet points following the Google XYZ formula: "Accomplished [X] as measured by [Y], by doing [Z]" (e.g. reduced query latency by 35%).
            </p>
          </div>

          <div className="space-y-1.5 p-4 rounded-xl bg-navy-50/60 border border-navy-100/70">
            <div className="font-bold text-navy-900 flex items-center gap-1.5">
              <CheckCircle2 className="w-4 h-4 text-emerald-600" />
              Tailor Technical Tags
            </div>
            <p className="leading-relaxed">
              Highlight the specific languages, databases, and frameworks relevant to the internship description to match ATS keyword scanners.
            </p>
          </div>

          <div className="space-y-1.5 p-4 rounded-xl bg-navy-50/60 border border-navy-100/70">
            <div className="font-bold text-navy-900 flex items-center gap-1.5">
              <CheckCircle2 className="w-4 h-4 text-emerald-600" />
              Keep Formatting Clean
            </div>
            <p className="leading-relaxed">
              Export to high-resolution standard single-page or two-page PDF directly using our built-in PDF generator without formatting drift.
            </p>
          </div>
        </div>
      </Card>

      {/* Template Selection Modal for New Resume */}
      <Modal
        isOpen={isNewModalOpen}
        onClose={() => setIsNewModalOpen(false)}
        title="Choose a Starting Template"
        maxWidth="max-w-2xl"
      >
        <div className="space-y-5 text-left">
          <p className="text-xs text-navy-500">
            Select an aesthetic design foundation for your resume. You can switch templates anytime in the live editor.
          </p>

          <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
            {templates.map((tmpl) => {
              const isSelected = selectedTemplate === tmpl.id;
              return (
                <div
                  key={tmpl.id}
                  onClick={() => setSelectedTemplate(tmpl.id)}
                  className={`p-4 rounded-2xl border-2 transition-all cursor-pointer flex flex-col justify-between select-none ${
                    isSelected
                      ? 'border-primary-500 bg-primary-50/40 shadow-sm ring-1 ring-primary-500'
                      : 'border-navy-200/80 bg-white hover:border-navy-300 hover:bg-navy-50/30'
                  }`}
                >
                  <div>
                    {/* Visual miniature representation */}
                    <div className="h-28 rounded-xl bg-white border border-navy-200/90 p-2.5 mb-3 flex flex-col justify-between shadow-inner">
                      <div className="space-y-1.5">
                        <div
                          className="h-2.5 rounded-sm w-3/4"
                          style={{ backgroundColor: tmpl.accentColor }}
                        />
                        <div className="h-1 bg-navy-200 rounded w-1/2" />
                        <div className="h-1 bg-navy-100 rounded w-full" />
                      </div>
                      <div className="space-y-1">
                        <div className="h-1 bg-navy-200 rounded w-2/3" />
                        <div className="h-1 bg-navy-100 rounded w-5/6" />
                      </div>
                    </div>

                    <h4 className="text-xs font-bold text-navy-900">{tmpl.name}</h4>
                    <p className="text-[11px] text-navy-500 mt-1 leading-relaxed">
                      {tmpl.description}
                    </p>
                  </div>

                  <div className="mt-3 pt-2 border-t border-navy-100 flex items-center justify-between">
                    <span className="text-[10px] font-semibold text-primary-600">
                      {isSelected ? 'Selected' : 'Click to Pick'}
                    </span>
                    <div
                      className={`w-4 h-4 rounded-full border flex items-center justify-center ${
                        isSelected
                          ? 'border-primary-600 bg-primary-600 text-white'
                          : 'border-navy-300 bg-white'
                      }`}
                    >
                      {isSelected && <div className="w-1.5 h-1.5 rounded-full bg-white" />}
                    </div>
                  </div>
                </div>
              );
            })}
          </div>

          <div className="flex items-center justify-end gap-3 pt-4 border-t border-navy-100">
            <Button variant="outline" size="sm" onClick={() => setIsNewModalOpen(false)}>
              Cancel
            </Button>
            <Button variant="primary" size="sm" onClick={handleStartNew} icon={Plus}>
              Continue to Editor
            </Button>
          </div>
        </div>
      </Modal>

      {/* Delete Confirmation Dialog */}
      <ConfirmDialog
        isOpen={Boolean(deleteTargetId)}
        onClose={() => setDeleteTargetId(null)}
        onConfirm={handleDeleteConfirm}
        title="Delete Resume"
        message="Are you sure you want to delete this resume? This action cannot be undone."
        confirmText={isDeleting ? 'Deleting...' : 'Delete'}
        confirmVariant="danger"
      />
    </div>
  );
};

export default CVBuilderPage;
