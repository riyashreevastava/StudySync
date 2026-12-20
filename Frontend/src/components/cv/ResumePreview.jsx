import React from 'react';
import {
  Mail,
  Phone,
  MapPin,
  Linkedin,
  Github,
  Globe,
  ExternalLink,
  GraduationCap,
  Briefcase,
  Code2,
  FolderGit2,
  Award,
  CheckCircle2,
  Sparkles
} from 'lucide-react';

export const ResumePreview = ({ resume, templateId: propTemplateId, className = '' }) => {
  if (!resume) return null;

  const templateId = propTemplateId || resume.templateId || 'modern-blue';
  const {
    personalInfo = {},
    summary = '',
    education = [],
    technicalSkills = {},
    softSkills = [],
    projects = [],
    experience = [],
    certifications = [],
    achievements = [],
  } = resume;

  // Flattened technical skills categories
  const skillCategories = [
    { label: 'Languages', items: technicalSkills.languages || [] },
    { label: 'Frameworks & Libs', items: technicalSkills.frameworks || [] },
    { label: 'Developer Tools', items: technicalSkills.developerTools || [] },
    { label: 'Databases & Cloud', items: technicalSkills.databases || [] },
  ].filter((c) => c.items.length > 0);

  // -------------------------------------------------------------
  // TEMPLATE 1: Modern Blue (Clean tech layout with blue/cyan accents)
  // -------------------------------------------------------------
  if (templateId === 'modern-blue') {
    return (
      <div
        className={`bg-white text-navy-900 shadow-xl rounded-2xl p-8 md:p-12 max-w-[210mm] mx-auto min-h-[297mm] transition-all print:shadow-none print:p-0 print:m-0 print:w-full print:max-w-none print:rounded-none ${className}`}
      >
        {/* Top Header */}
        <div className="border-b-2 border-primary-500 pb-6 mb-6">
          <div className="flex flex-col md:flex-row md:items-baseline justify-between gap-2">
            <div>
              <h1 className="text-2xl md:text-3xl font-extrabold text-navy-900 tracking-tight">
                {personalInfo.fullName || 'Your Full Name'}
              </h1>
              <p className="text-sm md:text-base font-semibold text-primary-600 mt-1">
                {personalInfo.title || 'Target Job Title / Field'}
              </p>
            </div>
          </div>

          {/* Contact Details Bar */}
          <div className="flex flex-wrap items-center gap-y-2 gap-x-4 mt-4 text-xs text-navy-600">
            {personalInfo.email && (
              <span className="flex items-center gap-1.5 hover:text-primary-600 transition-colors">
                <Mail className="w-3.5 h-3.5 text-primary-500 shrink-0" />
                <a href={`mailto:${personalInfo.email}`}>{personalInfo.email}</a>
              </span>
            )}
            {personalInfo.phone && (
              <span className="flex items-center gap-1.5">
                <Phone className="w-3.5 h-3.5 text-primary-500 shrink-0" />
                <span>{personalInfo.phone}</span>
              </span>
            )}
            {personalInfo.location && (
              <span className="flex items-center gap-1.5">
                <MapPin className="w-3.5 h-3.5 text-primary-500 shrink-0" />
                <span>{personalInfo.location}</span>
              </span>
            )}
            {personalInfo.linkedin && (
              <a
                href={personalInfo.linkedin}
                target="_blank"
                rel="noreferrer"
                className="flex items-center gap-1.5 text-primary-600 hover:underline"
              >
                <Linkedin className="w-3.5 h-3.5 shrink-0" />
                <span>LinkedIn</span>
              </a>
            )}
            {personalInfo.github && (
              <a
                href={personalInfo.github}
                target="_blank"
                rel="noreferrer"
                className="flex items-center gap-1.5 text-primary-600 hover:underline"
              >
                <Github className="w-3.5 h-3.5 shrink-0" />
                <span>GitHub</span>
              </a>
            )}
            {personalInfo.website && (
              <a
                href={personalInfo.website}
                target="_blank"
                rel="noreferrer"
                className="flex items-center gap-1.5 text-primary-600 hover:underline"
              >
                <Globe className="w-3.5 h-3.5 shrink-0" />
                <span>Portfolio</span>
              </a>
            )}
          </div>
        </div>

        {/* Summary / Objective */}
        {summary && (
          <section className="mb-6">
            <h2 className="text-xs font-bold uppercase tracking-wider text-primary-700 bg-primary-50/70 border-l-4 border-primary-500 px-3 py-1 mb-2.5 rounded-r">
              Professional Summary
            </h2>
            <p className="text-xs md:text-sm text-navy-700 leading-relaxed pl-1 text-justify">
              {summary}
            </p>
          </section>
        )}

        {/* Technical & Soft Skills */}
        {(skillCategories.length > 0 || softSkills.length > 0) && (
          <section className="mb-6">
            <h2 className="text-xs font-bold uppercase tracking-wider text-primary-700 bg-primary-50/70 border-l-4 border-primary-500 px-3 py-1 mb-2.5 rounded-r">
              Technical & Core Competencies
            </h2>
            <div className="space-y-1.5 pl-1 text-xs">
              {skillCategories.map((cat, idx) => (
                <div key={idx} className="flex flex-col sm:flex-row sm:items-baseline gap-1">
                  <span className="font-bold text-navy-800 w-36 shrink-0">{cat.label}:</span>
                  <div className="flex flex-wrap gap-1">
                    {cat.items.map((skill, sIdx) => (
                      <span
                        key={sIdx}
                        className="bg-navy-50 text-navy-700 px-2 py-0.5 rounded text-[11px] font-medium border border-navy-200/60"
                      >
                        {skill}
                      </span>
                    ))}
                  </div>
                </div>
              ))}
              {softSkills.length > 0 && (
                <div className="flex flex-col sm:flex-row sm:items-baseline gap-1 pt-1">
                  <span className="font-bold text-navy-800 w-36 shrink-0">Soft Skills:</span>
                  <span className="text-navy-700 leading-relaxed">
                    {softSkills.join(' • ')}
                  </span>
                </div>
              )}
            </div>
          </section>
        )}

        {/* Experience & Internships */}
        {experience.length > 0 && (
          <section className="mb-6">
            <h2 className="text-xs font-bold uppercase tracking-wider text-primary-700 bg-primary-50/70 border-l-4 border-primary-500 px-3 py-1 mb-2.5 rounded-r">
              Work Experience & Internships
            </h2>
            <div className="space-y-4 pl-1">
              {experience.map((exp) => (
                <div key={exp.id} className="text-xs">
                  <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-1">
                    <div>
                      <span className="font-bold text-sm text-navy-900">{exp.role}</span>
                      <span className="text-primary-600 font-semibold ml-2">
                        @ {exp.company}
                      </span>
                    </div>
                    <div className="text-navy-500 font-medium text-[11px]">
                      {exp.startDate} – {exp.current ? 'Present' : exp.endDate || 'Present'}
                      {exp.location ? ` | ${exp.location}` : ''}
                    </div>
                  </div>
                  {exp.bullets && exp.bullets.length > 0 && (
                    <ul className="mt-1.5 space-y-1 list-disc list-outside pl-4 text-navy-700 leading-relaxed">
                      {exp.bullets.map((b, bIdx) => (
                        <li key={bIdx}>{b}</li>
                      ))}
                    </ul>
                  )}
                </div>
              ))}
            </div>
          </section>
        )}

        {/* Projects */}
        {projects.length > 0 && (
          <section className="mb-6">
            <h2 className="text-xs font-bold uppercase tracking-wider text-primary-700 bg-primary-50/70 border-l-4 border-primary-500 px-3 py-1 mb-2.5 rounded-r">
              Key Projects
            </h2>
            <div className="space-y-3.5 pl-1">
              {projects.map((proj) => (
                <div key={proj.id} className="text-xs">
                  <div className="flex flex-col sm:flex-row sm:items-baseline justify-between gap-1">
                    <div className="flex items-center gap-2">
                      <span className="font-bold text-sm text-navy-900">{proj.title}</span>
                      {proj.link && (
                        <a
                          href={proj.link}
                          target="_blank"
                          rel="noreferrer"
                          className="text-primary-600 hover:text-primary-700 inline-flex items-center gap-0.5 text-[11px]"
                        >
                          <ExternalLink className="w-3 h-3" />
                          <span>Link</span>
                        </a>
                      )}
                    </div>
                    {proj.startDate && (
                      <span className="text-navy-400 text-[11px]">
                        {proj.startDate} – {proj.endDate || 'Present'}
                      </span>
                    )}
                  </div>
                  {proj.techStack && (
                    <p className="text-primary-700 font-semibold text-[11px] mt-0.5">
                      Tech Stack: <span className="font-normal text-navy-600">{proj.techStack}</span>
                    </p>
                  )}
                  {proj.bullets && proj.bullets.length > 0 && (
                    <ul className="mt-1 space-y-1 list-disc list-outside pl-4 text-navy-700 leading-relaxed">
                      {proj.bullets.map((b, bIdx) => (
                        <li key={bIdx}>{b}</li>
                      ))}
                    </ul>
                  )}
                </div>
              ))}
            </div>
          </section>
        )}

        {/* Education */}
        {education.length > 0 && (
          <section className="mb-6">
            <h2 className="text-xs font-bold uppercase tracking-wider text-primary-700 bg-primary-50/70 border-l-4 border-primary-500 px-3 py-1 mb-2.5 rounded-r">
              Education
            </h2>
            <div className="space-y-3 pl-1">
              {education.map((edu) => (
                <div key={edu.id} className="text-xs">
                  <div className="flex flex-col sm:flex-row sm:items-baseline justify-between gap-1">
                    <span className="font-bold text-sm text-navy-900">{edu.degree}</span>
                    <span className="text-navy-500 text-[11px] font-medium">
                      {edu.startDate} – {edu.endDate}
                    </span>
                  </div>
                  <div className="flex items-center justify-between text-navy-600 font-medium text-xs mt-0.5">
                    <span>{edu.institution}{edu.location ? `, ${edu.location}` : ''}</span>
                    {edu.gpa && <span className="font-bold text-primary-600">{edu.gpa}</span>}
                  </div>
                  {edu.highlights && (
                    <p className="text-[11px] text-navy-500 mt-1 leading-relaxed">
                      {edu.highlights}
                    </p>
                  )}
                </div>
              ))}
            </div>
          </section>
        )}

        {/* Certifications & Achievements Grid */}
        {(certifications.length > 0 || achievements.length > 0) && (
          <div className="grid grid-cols-1 md:grid-cols-2 gap-6 pt-2">
            {certifications.length > 0 && (
              <section>
                <h2 className="text-xs font-bold uppercase tracking-wider text-primary-700 bg-primary-50/70 border-l-4 border-primary-500 px-3 py-1 mb-2.5 rounded-r">
                  Certifications
                </h2>
                <div className="space-y-2 pl-1 text-xs">
                  {certifications.map((cert) => (
                    <div key={cert.id}>
                      <p className="font-bold text-navy-900">{cert.name}</p>
                      <p className="text-[11px] text-navy-500">
                        {cert.issuer} {cert.date ? `(${cert.date})` : ''}
                      </p>
                    </div>
                  ))}
                </div>
              </section>
            )}

            {achievements.length > 0 && (
              <section>
                <h2 className="text-xs font-bold uppercase tracking-wider text-primary-700 bg-primary-50/70 border-l-4 border-primary-500 px-3 py-1 mb-2.5 rounded-r">
                  Honors & Achievements
                </h2>
                <ul className="space-y-1 list-disc list-outside pl-4 text-xs text-navy-700 leading-relaxed">
                  {achievements.map((ach, aIdx) => (
                    <li key={aIdx}>{ach}</li>
                  ))}
                </ul>
              </section>
            )}
          </div>
        )}
      </div>
    );
  }

  // -------------------------------------------------------------
  // TEMPLATE 2: Minimal Professional (Traditional Slate / ATS Standard)
  // -------------------------------------------------------------
  if (templateId === 'minimal-professional') {
    return (
      <div
        className={`bg-white text-slate-900 shadow-xl rounded-2xl p-8 md:p-12 max-w-[210mm] mx-auto min-h-[297mm] font-serif transition-all print:shadow-none print:p-0 print:m-0 print:w-full print:max-w-none print:rounded-none ${className}`}
      >
        {/* Centered Classic Header */}
        <div className="text-center pb-5 mb-5 border-b border-slate-300">
          <h1 className="text-2xl md:text-3xl font-bold tracking-tight text-slate-900 uppercase">
            {personalInfo.fullName || 'YOUR NAME'}
          </h1>
          {personalInfo.title && (
            <p className="text-sm font-sans tracking-wide text-slate-600 mt-1 uppercase font-medium">
              {personalInfo.title}
            </p>
          )}

          <div className="flex flex-wrap items-center justify-center gap-x-3 gap-y-1 mt-2.5 text-xs font-sans text-slate-600">
            {personalInfo.email && <span>{personalInfo.email}</span>}
            {personalInfo.phone && <span>• {personalInfo.phone}</span>}
            {personalInfo.location && <span>• {personalInfo.location}</span>}
            {personalInfo.linkedin && <span>• <a href={personalInfo.linkedin} className="underline">LinkedIn</a></span>}
            {personalInfo.github && <span>• <a href={personalInfo.github} className="underline">GitHub</a></span>}
            {personalInfo.website && <span>• <a href={personalInfo.website} className="underline">Portfolio</a></span>}
          </div>
        </div>

        {/* Objective */}
        {summary && (
          <section className="mb-5">
            <h2 className="text-xs font-sans font-bold uppercase tracking-wider text-slate-900 border-b border-slate-300 pb-1 mb-2">
              Objective & Profile
            </h2>
            <p className="text-xs text-slate-700 leading-relaxed text-justify">
              {summary}
            </p>
          </section>
        )}

        {/* Education */}
        {education.length > 0 && (
          <section className="mb-5">
            <h2 className="text-xs font-sans font-bold uppercase tracking-wider text-slate-900 border-b border-slate-300 pb-1 mb-2">
              Education
            </h2>
            <div className="space-y-2.5">
              {education.map((edu) => (
                <div key={edu.id} className="text-xs">
                  <div className="flex justify-between font-bold text-slate-900">
                    <span>{edu.institution}{edu.location ? `, ${edu.location}` : ''}</span>
                    <span className="font-sans font-normal text-slate-500 text-[11px]">{edu.startDate} – {edu.endDate}</span>
                  </div>
                  <div className="flex justify-between text-slate-700 italic">
                    <span>{edu.degree}</span>
                    {edu.gpa && <span className="font-sans not-italic font-semibold">{edu.gpa}</span>}
                  </div>
                  {edu.highlights && <p className="text-[11px] text-slate-600 mt-0.5">{edu.highlights}</p>}
                </div>
              ))}
            </div>
          </section>
        )}

        {/* Experience */}
        {experience.length > 0 && (
          <section className="mb-5">
            <h2 className="text-xs font-sans font-bold uppercase tracking-wider text-slate-900 border-b border-slate-300 pb-1 mb-2">
              Experience
            </h2>
            <div className="space-y-3">
              {experience.map((exp) => (
                <div key={exp.id} className="text-xs">
                  <div className="flex justify-between font-bold text-slate-900">
                    <span>{exp.company}{exp.location ? `, ${exp.location}` : ''}</span>
                    <span className="font-sans font-normal text-slate-500 text-[11px]">{exp.startDate} – {exp.current ? 'Present' : exp.endDate}</span>
                  </div>
                  <div className="text-slate-700 italic">{exp.role}</div>
                  {exp.bullets && (
                    <ul className="list-disc list-outside pl-4 mt-1 space-y-0.5 text-slate-700">
                      {exp.bullets.map((b, i) => (
                        <li key={i}>{b}</li>
                      ))}
                    </ul>
                  )}
                </div>
              ))}
            </div>
          </section>
        )}

        {/* Projects */}
        {projects.length > 0 && (
          <section className="mb-5">
            <h2 className="text-xs font-sans font-bold uppercase tracking-wider text-slate-900 border-b border-slate-300 pb-1 mb-2">
              Projects
            </h2>
            <div className="space-y-3">
              {projects.map((p) => (
                <div key={p.id} className="text-xs">
                  <div className="flex justify-between items-baseline font-bold text-slate-900">
                    <span>{p.title} {p.techStack ? <span className="font-normal font-sans text-slate-600 text-[11px]">| {p.techStack}</span> : ''}</span>
                    {p.startDate && <span className="font-sans font-normal text-slate-500 text-[11px]">{p.startDate} – {p.endDate}</span>}
                  </div>
                  {p.bullets && (
                    <ul className="list-disc list-outside pl-4 mt-1 space-y-0.5 text-slate-700">
                      {p.bullets.map((b, i) => (
                        <li key={i}>{b}</li>
                      ))}
                    </ul>
                  )}
                </div>
              ))}
            </div>
          </section>
        )}

        {(certifications.length > 0 || achievements.length > 0) && <section className="mb-5">
          {certifications.length > 0 && <div className="mb-4"><h2 className="text-xs font-sans font-bold uppercase tracking-wider text-slate-900 border-b border-slate-300 pb-1 mb-2">Certifications</h2><ul className="list-disc list-outside pl-4 space-y-1 text-xs text-slate-700">{certifications.map((cert) => <li key={cert.id}>{cert.name}{cert.issuer ? ` — ${cert.issuer}` : ''}{cert.date ? ` (${cert.date})` : ''}</li>)}</ul></div>}
          {achievements.length > 0 && <div><h2 className="text-xs font-sans font-bold uppercase tracking-wider text-slate-900 border-b border-slate-300 pb-1 mb-2">Honors & Achievements</h2><ul className="list-disc list-outside pl-4 space-y-1 text-xs text-slate-700">{achievements.map((achievement, i) => <li key={i}>{achievement}</li>)}</ul></div>}
        </section>}

        {/* Skills */}
        {skillCategories.length > 0 && (
          <section className="mb-5">
            <h2 className="text-xs font-sans font-bold uppercase tracking-wider text-slate-900 border-b border-slate-300 pb-1 mb-2">
              Skills & Proficiencies
            </h2>
            <div className="space-y-1 text-xs">
              {skillCategories.map((cat, i) => (
                <div key={i} className="flex">
                  <span className="font-bold text-slate-900 w-36 shrink-0">{cat.label}:</span>
                  <span className="text-slate-700">{cat.items.join(', ')}</span>
                </div>
              ))}
            </div>
          </section>
        )}
      </div>
    );
  }

  // -------------------------------------------------------------
  // TEMPLATE 3: Student / Fresher (Promotes Education & Projects, Purple Theme)
  // -------------------------------------------------------------
  return (
    <div
      className={`bg-white text-navy-950 shadow-xl rounded-2xl p-8 md:p-12 max-w-[210mm] mx-auto min-h-[297mm] transition-all print:shadow-none print:p-0 print:m-0 print:w-full print:max-w-none print:rounded-none ${className}`}
    >
      {/* Student Banner Header */}
      <div className="bg-gradient-to-r from-secondary-600 via-secondary-500 to-primary-600 text-white rounded-2xl p-6 md:p-8 mb-6 shadow-md print:bg-white print:text-navy-900 print:p-0 print:border-b-2 print:border-secondary-500">
        <h1 className="text-2xl md:text-3xl font-extrabold tracking-tight">
          {personalInfo.fullName || 'Student Name'}
        </h1>
        <p className="text-sm md:text-base font-medium opacity-90 mt-1">
          {personalInfo.title || 'Computer Science Student'}
        </p>

        <div className="flex flex-wrap items-center gap-3 mt-4 text-xs opacity-95">
          {personalInfo.email && (
            <span className="flex items-center gap-1">
              <Mail className="w-3.5 h-3.5" />
              <span>{personalInfo.email}</span>
            </span>
          )}
          {personalInfo.phone && (
            <span className="flex items-center gap-1">
              <Phone className="w-3.5 h-3.5" />
              <span>{personalInfo.phone}</span>
            </span>
          )}
          {personalInfo.location && (
            <span className="flex items-center gap-1">
              <MapPin className="w-3.5 h-3.5" />
              <span>{personalInfo.location}</span>
            </span>
          )}
          {personalInfo.github && (
            <span className="flex items-center gap-1">
              <Github className="w-3.5 h-3.5" />
              <span>GitHub</span>
            </span>
          )}
          {personalInfo.linkedin && (
            <span className="flex items-center gap-1">
              <Linkedin className="w-3.5 h-3.5" />
              <span>LinkedIn</span>
            </span>
          )}
          {personalInfo.website && <span className="flex items-center gap-1"><ExternalLink className="w-3.5 h-3.5" /><span>Portfolio</span></span>}
        </div>
      </div>

      {/* Career Goal */}
      {summary && (
        <section className="mb-6">
          <h2 className="text-xs font-bold uppercase tracking-wider text-secondary-700 flex items-center gap-1.5 pb-1 mb-2 border-b-2 border-secondary-100">
            <Sparkles className="w-3.5 h-3.5 text-secondary-500" /> Career Objective
          </h2>
          <p className="text-xs md:text-sm text-navy-700 leading-relaxed">
            {summary}
          </p>
        </section>
      )}

      {/* Education (Front & Center) */}
      {education.length > 0 && (
        <section className="mb-6">
          <h2 className="text-xs font-bold uppercase tracking-wider text-secondary-700 flex items-center gap-1.5 pb-1 mb-2 border-b-2 border-secondary-100">
            <GraduationCap className="w-3.5 h-3.5 text-secondary-500" /> Academic Background
          </h2>
          <div className="space-y-3">
            {education.map((edu) => (
              <div key={edu.id} className="p-3 bg-secondary-50/40 rounded-xl border border-secondary-100 text-xs">
                <div className="flex justify-between items-baseline">
                  <span className="font-bold text-sm text-navy-900">{edu.degree}</span>
                  <span className="text-secondary-700 font-semibold text-[11px]">{edu.startDate} – {edu.endDate}</span>
                </div>
                <div className="flex justify-between text-navy-600 mt-0.5">
                  <span>{edu.institution}{edu.location ? ` • ${edu.location}` : ''}</span>
                  {edu.gpa && <span className="font-bold text-secondary-600">{edu.gpa}</span>}
                </div>
                {edu.highlights && (
                  <p className="text-[11px] text-navy-500 mt-1 leading-relaxed">
                    {edu.highlights}
                  </p>
                )}
              </div>
            ))}
          </div>
        </section>
      )}

      {/* Projects Showcase */}
      {projects.length > 0 && (
        <section className="mb-6">
          <h2 className="text-xs font-bold uppercase tracking-wider text-secondary-700 flex items-center gap-1.5 pb-1 mb-2 border-b-2 border-secondary-100">
            <FolderGit2 className="w-3.5 h-3.5 text-secondary-500" /> Capstone & Technical Projects
          </h2>
          <div className="space-y-3.5">
            {projects.map((proj) => (
              <div key={proj.id} className="text-xs">
                <div className="flex justify-between items-baseline">
                  <span className="font-bold text-sm text-navy-900">{proj.title}</span>
                  {proj.startDate && <span className="text-navy-400 text-[11px]">{proj.startDate} – {proj.endDate}</span>}
                </div>
                {proj.techStack && (
                  <div className="flex flex-wrap gap-1 my-1">
                    {proj.techStack.split(',').map((t, idx) => (
                      <span key={idx} className="bg-secondary-100/70 text-secondary-800 text-[10px] font-semibold px-2 py-0.5 rounded-full">
                        {t.trim()}
                      </span>
                    ))}
                  </div>
                )}
                {proj.bullets && (
                  <ul className="list-disc list-outside pl-4 space-y-0.5 text-navy-700 mt-1">
                    {proj.bullets.map((b, idx) => (
                      <li key={idx}>{b}</li>
                    ))}
                  </ul>
                )}
              </div>
            ))}
          </div>
        </section>
      )}

      {/* Skills */}
      {skillCategories.length > 0 && (
        <section className="mb-6">
          <h2 className="text-xs font-bold uppercase tracking-wider text-secondary-700 flex items-center gap-1.5 pb-1 mb-2 border-b-2 border-secondary-100">
            <Code2 className="w-3.5 h-3.5 text-secondary-500" /> Technical Skills & Tools
          </h2>
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-3 text-xs">
            {skillCategories.map((cat, idx) => (
              <div key={idx} className="p-2.5 bg-navy-50/50 rounded-xl border border-navy-100">
                <p className="font-bold text-navy-900 text-[11px] uppercase tracking-wide mb-1.5 text-secondary-700">
                  {cat.label}
                </p>
                <div className="flex flex-wrap gap-1">
                  {cat.items.map((item, sIdx) => (
                    <span key={sIdx} className="bg-white text-navy-800 border border-navy-200 text-[11px] px-2 py-0.5 rounded font-medium">
                      {item}
                    </span>
                  ))}
                </div>
              </div>
            ))}
          </div>
        </section>
      )}

      {/* Achievements & Activities */}
      {certifications.length > 0 && (
        <section className="mb-4">
          <h2 className="text-xs font-bold uppercase tracking-wider text-secondary-700 flex items-center gap-1.5 pb-1 mb-2 border-b-2 border-secondary-100"><Award className="w-3.5 h-3.5 text-secondary-500" /> Certifications</h2>
          <ul className="list-disc list-outside pl-4 text-xs text-navy-700 space-y-1">{certifications.map((cert) => <li key={cert.id}>{cert.name}{cert.issuer ? ` — ${cert.issuer}` : ''}{cert.date ? ` (${cert.date})` : ''}</li>)}</ul>
        </section>
      )}
      {achievements.length > 0 && (
        <section className="mb-4">
          <h2 className="text-xs font-bold uppercase tracking-wider text-secondary-700 flex items-center gap-1.5 pb-1 mb-2 border-b-2 border-secondary-100">
            <Award className="w-3.5 h-3.5 text-secondary-500" /> Extracurriculars & Honors
          </h2>
          <ul className="list-disc list-outside pl-4 text-xs text-navy-700 space-y-1">
            {achievements.map((ach, idx) => (
              <li key={idx}>{ach}</li>
            ))}
          </ul>
        </section>
      )}
    </div>
  );
};

export default ResumePreview;
