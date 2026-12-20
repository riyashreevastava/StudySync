import React, { useState, useEffect } from 'react';
import { useParams, Link, useNavigate } from 'react-router-dom';
import {
  FileText,
  Printer,
  Edit3,
  ArrowLeft,
  Copy,
  Share2,
  Check,
  Sparkles,
  Layout,
  AlertCircle
} from 'lucide-react';
import Button from '../../components/ui/Button';
import Badge from '../../components/ui/Badge';
import LoadingSpinner from '../../components/ui/LoadingSpinner';
import ResumePreview from '../../components/cv/ResumePreview';
import { useToast } from '../../context/ToastContext';
import { getResumeById, saveResume, duplicateResume, getTemplates, downloadResumePdf } from '../../services/cvService';

export const CVPreviewPage = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const toast = useToast();

  const [resume, setResume] = useState(null);
  const [loading, setLoading] = useState(true);
  const [isExporting, setIsExporting] = useState(false);
  const [isChangingTemplate, setIsChangingTemplate] = useState(false);
  const [activeTemplate, setActiveTemplate] = useState('modern-blue');
  const [copied, setCopied] = useState(false);

  const templates = getTemplates();

  useEffect(() => {
    let isMounted = true;
    const fetchResume = async () => {
      try {
        setLoading(true);
        const data = await getResumeById(id);
        if (isMounted) {
          setResume(data);
          setActiveTemplate(data.templateId || 'modern-blue');
        }
      } catch (err) {
        toast.error(err.message || 'Resume record not found.');
        navigate('/cv-builder');
      } finally {
        if (isMounted) setLoading(false);
      }
    };

    fetchResume();
    return () => {
      isMounted = false;
    };
  }, [id, navigate, toast]);

  const handlePrint = async () => {
    if (!resume) return;
    setIsExporting(true);
    try {
      const res = await downloadResumePdf(resume.id, resume.title);
      if (res && res.success) {
        toast.success('Resume PDF downloaded successfully!');
      }
    } catch (err) {
      toast.error(err.message || 'Could not export PDF.');
    } finally {
      setIsExporting(false);
    }
  };

  const handleDuplicate = async () => {
    if (!resume) return;
    try {
      const cloned = await duplicateResume(resume.id);
      toast.success(`"${resume.title}" duplicated!`, 'Resume Cloned');
      navigate(`/cv-builder/${cloned.id}/edit`);
    } catch (err) {
      toast.error(err.message || 'Failed to duplicate resume.');
    }
  };

  const handleTemplateChange = async (templateId) => {
    if (!resume || templateId === resume.templateId || isChangingTemplate) return;
    setIsChangingTemplate(true);
    try {
      const saved = await saveResume({ ...resume, templateId });
      setResume(saved);
      setActiveTemplate(saved.templateId);
      toast.success('Resume template updated.');
    } catch (err) {
      toast.error(err.message || 'Could not save the selected template.');
    } finally {
      setIsChangingTemplate(false);
    }
  };

  const handleCopyLink = async () => {
    try {
      await navigator.clipboard.writeText(window.location.href);
      setCopied(true);
      toast.success('Preview link copied to clipboard!');
      setTimeout(() => setCopied(false), 2000);
    } catch {
      toast.error('Could not copy the preview link.');
    }
  };

  if (loading) {
    return (
      <div className="py-24 flex flex-col items-center justify-center">
        <LoadingSpinner size="xl" message="Rendering your document preview..." />
      </div>
    );
  }

  if (!resume) {
    return (
      <div className="max-w-xl mx-auto py-12 text-center animate-fade-in">
        <div className="w-16 h-16 rounded-3xl bg-rose-50 text-rose-500 mx-auto flex items-center justify-center mb-4 border border-rose-100">
          <AlertCircle className="w-8 h-8" />
        </div>
        <h2 className="text-xl font-bold text-navy-900">Resume Not Found</h2>
        <p className="text-xs text-navy-500 mt-1 mb-6">
          Could not retrieve the resume for ID ({id}).
        </p>
        <Link to="/cv-builder">
          <Button variant="outline" icon={ArrowLeft}>
            Back to CV Builder
          </Button>
        </Link>
      </div>
    );
  }

  return (
    <div className="space-y-6 max-w-5xl mx-auto animate-fade-in">
      {/* Top Floating Control Bar (Hidden when printing) */}
      <div className="p-4 md:p-5 bg-white rounded-2xl border border-navy-100 shadow-soft flex flex-col md:flex-row md:items-center justify-between gap-4 no-print">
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
          <div>
            <h1 className="text-base md:text-lg font-bold text-navy-900 truncate max-w-md">
              {resume.title}
            </h1>
            <p className="text-xs text-navy-500">
              High-Fidelity Document Preview • Ready for PDF Export
            </p>
          </div>
        </div>

        {/* Action Controls */}
        <div className="flex flex-wrap items-center gap-2.5">
          {/* Template Switcher */}
          <div className="flex items-center gap-1 p-1 bg-navy-50 rounded-xl border border-navy-100 text-xs">
            {templates.map((tmpl) => (
              <button
                key={tmpl.id}
                type="button"
                onClick={() => handleTemplateChange(tmpl.id)}
                disabled={isChangingTemplate}
                aria-pressed={activeTemplate === tmpl.id}
                className={`px-2.5 py-1.5 rounded-lg font-semibold transition-all ${
                  activeTemplate === tmpl.id
                    ? 'bg-white text-navy-900 shadow-sm'
                    : 'text-navy-500 hover:text-navy-800'
                }`}
              >
                {tmpl.name}
              </button>
            ))}
          </div>

          <Link to={`/cv-builder/${resume.id}/edit`}>
            <Button variant="outline" size="sm" icon={Edit3}>
              Edit Resume
            </Button>
          </Link>

          <Button variant="outline" size="sm" icon={Copy} onClick={handleDuplicate}>
            Duplicate
          </Button>

          <Button
            variant="outline"
            size="sm"
            icon={copied ? Check : Share2}
            onClick={handleCopyLink}
          >
            {copied ? 'Copied' : 'Share'}
          </Button>

          <Button
            variant="primary"
            size="sm"
            icon={Printer}
            onClick={handlePrint}
            loading={isExporting}
          >
            {isExporting ? 'Exporting...' : 'Export PDF'}
          </Button>
        </div>
      </div>

      {/* Main Resume Sheet Document Canvas */}
      <div className="py-2 print:p-0">
        <ResumePreview
          resume={resume}
          templateId={activeTemplate}
          className="print-sheet"
        />
      </div>
    </div>
  );
};

export default CVPreviewPage;
