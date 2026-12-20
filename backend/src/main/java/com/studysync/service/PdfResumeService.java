package com.studysync.service;

import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.lowagie.text.pdf.draw.LineSeparator;
import com.studysync.dto.*;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;

@Service
public class PdfResumeService {

    public byte[] generateResumePdf(ResumeDTO resume) {
        if (resume == null) {
            throw new IllegalArgumentException("Resume data cannot be null");
        }

        String templateId = resume.getTemplateId();
        if (templateId == null || templateId.trim().isEmpty()) {
            templateId = "modern-blue";
        }

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4, 36, 36, 36, 36);

        try {
            PdfWriter.getInstance(document, baos);
            document.open();

            switch (templateId.toLowerCase()) {
                case "minimal-professional":
                    renderMinimalTemplate(document, resume);
                    break;
                case "student-fresher":
                    renderFresherTemplate(document, resume);
                    break;
                case "modern-blue":
                default:
                    renderModernBlueTemplate(document, resume);
                    break;
            }

            document.close();
        } catch (DocumentException e) {
            throw new RuntimeException("Error rendering PDF resume: " + e.getMessage(), e);
        }

        return baos.toByteArray();
    }

    // ==========================================
    // Template 1: Modern Blue
    // ==========================================
    private void renderModernBlueTemplate(Document doc, ResumeDTO resume) throws DocumentException {
        Color primaryColor = new Color(29, 78, 216);    // #1d4ed8
        Color darkText = new Color(15, 23, 42);         // #0f172a
        Color mutedText = new Color(71, 85, 105);       // #475569
        Color dividerColor = new Color(219, 234, 254);  // #dbeafe

        Font nameFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 22, primaryColor);
        Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, mutedText);
        Font contactFont = FontFactory.getFont(FontFactory.HELVETICA, 9, mutedText);
        Font sectionFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, primaryColor);
        Font bodyFont = FontFactory.getFont(FontFactory.HELVETICA, 9.5f, darkText);
        Font boldBodyFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9.5f, darkText);
        Font italicMuted = FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 9, mutedText);

        PersonalInfoDTO info = resume.getPersonalInfo();

        // 1. Header Banner
        Paragraph namePara = new Paragraph(safe(info.getFullName(), "Your Name"), nameFont);
        namePara.setSpacingAfter(2);
        doc.add(namePara);

        String profTitle = safe(info.getTitle(), resume.getTargetRole());
        if (!profTitle.isEmpty()) {
            Paragraph titlePara = new Paragraph(profTitle, titleFont);
            titlePara.setSpacingAfter(4);
            doc.add(titlePara);
        }

        // Contact Line
        List<String> contacts = buildContactItems(info);
        if (!contacts.isEmpty()) {
            Paragraph contactPara = new Paragraph(String.join("  |  ", contacts), contactFont);
            contactPara.setSpacingAfter(10);
            doc.add(contactPara);
        }

        // Horizontal Line
        LineSeparator sep = new LineSeparator(1.5f, 100, primaryColor, Element.ALIGN_CENTER, -2);
        doc.add(new Chunk(sep));
        doc.add(new Paragraph(" "));

        // 2. Summary
        if (hasText(resume.getSummary())) {
            addSectionHeader(doc, "PROFESSIONAL SUMMARY", sectionFont, primaryColor);
            Paragraph p = new Paragraph(resume.getSummary().trim(), bodyFont);
            p.setSpacingAfter(10);
            doc.add(p);
        }

        // 3. Education
        if (resume.getEducation() != null && !resume.getEducation().isEmpty()) {
            addSectionHeader(doc, "EDUCATION", sectionFont, primaryColor);
            for (EducationItemDTO edu : resume.getEducation()) {
                renderEducationItem(doc, edu, boldBodyFont, bodyFont, italicMuted);
            }
        }

        // 4. Technical Skills
        if (resume.getTechnicalSkills() != null) {
            renderSkillsSection(doc, resume.getTechnicalSkills(), resume.getSoftSkills(), sectionFont, primaryColor, boldBodyFont, bodyFont);
        }

        // 5. Projects
        if (resume.getProjects() != null && !resume.getProjects().isEmpty()) {
            addSectionHeader(doc, "FEATURED PROJECTS", sectionFont, primaryColor);
            for (ProjectItemDTO proj : resume.getProjects()) {
                renderProjectItem(doc, proj, boldBodyFont, bodyFont, italicMuted, primaryColor);
            }
        }

        // 6. Experience
        if (resume.getExperience() != null && !resume.getExperience().isEmpty()) {
            addSectionHeader(doc, "EXPERIENCE & INTERNSHIPS", sectionFont, primaryColor);
            for (ExperienceItemDTO exp : resume.getExperience()) {
                renderExperienceItem(doc, exp, boldBodyFont, bodyFont, italicMuted);
            }
        }

        // 7. Certifications & Achievements
        renderCertsAndAchievements(doc, resume, sectionFont, primaryColor, boldBodyFont, bodyFont, italicMuted);
    }

    // ==========================================
    // Template 2: Minimal Professional
    // ==========================================
    private void renderMinimalTemplate(Document doc, ResumeDTO resume) throws DocumentException {
        Color primaryColor = new Color(15, 23, 42);     // #0f172a
        Color darkText = new Color(30, 41, 59);         // #1e293b
        Color mutedText = new Color(100, 116, 139);     // #64748b
        Color subtleLine = new Color(203, 213, 225);    // #cbd5e1

        Font nameFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 20, primaryColor);
        Font titleFont = FontFactory.getFont(FontFactory.HELVETICA, 11, mutedText);
        Font contactFont = FontFactory.getFont(FontFactory.HELVETICA, 8.5f, mutedText);
        Font sectionFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10.5f, primaryColor);
        Font bodyFont = FontFactory.getFont(FontFactory.HELVETICA, 9, darkText);
        Font boldBodyFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, darkText);
        Font italicMuted = FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 8.5f, mutedText);

        PersonalInfoDTO info = resume.getPersonalInfo();

        // Minimal Header (Centered)
        Paragraph namePara = new Paragraph(safe(info.getFullName(), "Candidate Name").toUpperCase(), nameFont);
        namePara.setAlignment(Element.ALIGN_CENTER);
        namePara.setSpacingAfter(2);
        doc.add(namePara);

        String profTitle = safe(info.getTitle(), resume.getTargetRole());
        if (!profTitle.isEmpty()) {
            Paragraph titlePara = new Paragraph(profTitle, titleFont);
            titlePara.setAlignment(Element.ALIGN_CENTER);
            titlePara.setSpacingAfter(4);
            doc.add(titlePara);
        }

        List<String> contacts = buildContactItems(info);
        if (!contacts.isEmpty()) {
            Paragraph contactPara = new Paragraph(String.join("  \u2022  ", contacts), contactFont);
            contactPara.setAlignment(Element.ALIGN_CENTER);
            contactPara.setSpacingAfter(10);
            doc.add(contactPara);
        }

        LineSeparator sep = new LineSeparator(0.75f, 100, subtleLine, Element.ALIGN_CENTER, -2);
        doc.add(new Chunk(sep));
        doc.add(new Paragraph(" "));

        // Summary
        if (hasText(resume.getSummary())) {
            addMinimalSectionHeader(doc, "CAREER SUMMARY", sectionFont, subtleLine);
            Paragraph p = new Paragraph(resume.getSummary().trim(), bodyFont);
            p.setSpacingAfter(8);
            doc.add(p);
        }

        // Experience First for Professional
        if (resume.getExperience() != null && !resume.getExperience().isEmpty()) {
            addMinimalSectionHeader(doc, "PROFESSIONAL EXPERIENCE", sectionFont, subtleLine);
            for (ExperienceItemDTO exp : resume.getExperience()) {
                renderExperienceItem(doc, exp, boldBodyFont, bodyFont, italicMuted);
            }
        }

        // Education
        if (resume.getEducation() != null && !resume.getEducation().isEmpty()) {
            addMinimalSectionHeader(doc, "EDUCATION", sectionFont, subtleLine);
            for (EducationItemDTO edu : resume.getEducation()) {
                renderEducationItem(doc, edu, boldBodyFont, bodyFont, italicMuted);
            }
        }

        // Projects
        if (resume.getProjects() != null && !resume.getProjects().isEmpty()) {
            addMinimalSectionHeader(doc, "KEY PROJECTS", sectionFont, subtleLine);
            for (ProjectItemDTO proj : resume.getProjects()) {
                renderProjectItem(doc, proj, boldBodyFont, bodyFont, italicMuted, primaryColor);
            }
        }

        // Skills
        if (resume.getTechnicalSkills() != null) {
            renderSkillsSection(doc, resume.getTechnicalSkills(), resume.getSoftSkills(), sectionFont, subtleLine, boldBodyFont, bodyFont);
        }

        // Certifications & Achievements
        renderCertsAndAchievements(doc, resume, sectionFont, subtleLine, boldBodyFont, bodyFont, italicMuted);
    }

    // ==========================================
    // Template 3: Student / Fresher
    // ==========================================
    private void renderFresherTemplate(Document doc, ResumeDTO resume) throws DocumentException {
        Color primaryColor = new Color(67, 56, 202);    // #4338ca (Indigo)
        Color accentColor = new Color(5, 150, 105);     // #059669 (Emerald)
        Color darkText = new Color(17, 24, 39);         // #111827
        Color mutedText = new Color(75, 85, 99);        // #4b5563

        Font nameFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 22, primaryColor);
        Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, accentColor);
        Font contactFont = FontFactory.getFont(FontFactory.HELVETICA, 8.5f, mutedText);
        Font sectionFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, primaryColor);
        Font bodyFont = FontFactory.getFont(FontFactory.HELVETICA, 9.5f, darkText);
        Font boldBodyFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9.5f, darkText);
        Font italicMuted = FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 9, mutedText);

        PersonalInfoDTO info = resume.getPersonalInfo();

        // Student Header with Left Accent
        Paragraph namePara = new Paragraph(safe(info.getFullName(), "Student / Fresher"), nameFont);
        namePara.setSpacingAfter(2);
        doc.add(namePara);

        String profTitle = safe(info.getTitle(), resume.getTargetRole() != null ? resume.getTargetRole() : "Aspiring Software Engineer");
        Paragraph titlePara = new Paragraph(profTitle, titleFont);
        titlePara.setSpacingAfter(4);
        doc.add(titlePara);

        List<String> contacts = buildContactItems(info);
        if (!contacts.isEmpty()) {
            Paragraph contactPara = new Paragraph(String.join("  \u2022  ", contacts), contactFont);
            contactPara.setSpacingAfter(10);
            doc.add(contactPara);
        }

        LineSeparator sep = new LineSeparator(2f, 100, primaryColor, Element.ALIGN_CENTER, -2);
        doc.add(new Chunk(sep));
        doc.add(new Paragraph(" "));

        // Career Objective
        if (hasText(resume.getSummary())) {
            addSectionHeader(doc, "CAREER OBJECTIVE", sectionFont, primaryColor);
            Paragraph p = new Paragraph(resume.getSummary().trim(), bodyFont);
            p.setSpacingAfter(10);
            doc.add(p);
        }

        // Education First (Crucial for freshers)
        if (resume.getEducation() != null && !resume.getEducation().isEmpty()) {
            addSectionHeader(doc, "EDUCATION & ACADEMICS", sectionFont, primaryColor);
            for (EducationItemDTO edu : resume.getEducation()) {
                renderEducationItem(doc, edu, boldBodyFont, bodyFont, italicMuted);
            }
        }

        // Technical & Soft Skills
        if (resume.getTechnicalSkills() != null) {
            renderSkillsSection(doc, resume.getTechnicalSkills(), resume.getSoftSkills(), sectionFont, primaryColor, boldBodyFont, bodyFont);
        }

        // Academic & Personal Projects
        if (resume.getProjects() != null && !resume.getProjects().isEmpty()) {
            addSectionHeader(doc, "ACADEMIC & PERSONAL PROJECTS", sectionFont, primaryColor);
            for (ProjectItemDTO proj : resume.getProjects()) {
                renderProjectItem(doc, proj, boldBodyFont, bodyFont, italicMuted, primaryColor);
            }
        }

        // Internships / Experience
        if (resume.getExperience() != null && !resume.getExperience().isEmpty()) {
            addSectionHeader(doc, "INTERNSHIPS & PRACTICAL EXPERIENCE", sectionFont, primaryColor);
            for (ExperienceItemDTO exp : resume.getExperience()) {
                renderExperienceItem(doc, exp, boldBodyFont, bodyFont, italicMuted);
            }
        }

        // Certifications & Achievements
        renderCertsAndAchievements(doc, resume, sectionFont, primaryColor, boldBodyFont, bodyFont, italicMuted);
    }

    // ==========================================
    // Helper Renderers
    // ==========================================
    private void addSectionHeader(Document doc, String title, Font font, Color underlineColor) throws DocumentException {
        Paragraph p = new Paragraph(title, font);
        p.setSpacingBefore(8);
        p.setSpacingAfter(3);
        doc.add(p);
        LineSeparator line = new LineSeparator(1.2f, 100, underlineColor, Element.ALIGN_CENTER, -2);
        doc.add(new Chunk(line));
        doc.add(new Paragraph(" "));
    }

    private void addMinimalSectionHeader(Document doc, String title, Font font, Color lineColor) throws DocumentException {
        Paragraph p = new Paragraph(title, font);
        p.setSpacingBefore(8);
        p.setSpacingAfter(2);
        doc.add(p);
        LineSeparator line = new LineSeparator(0.5f, 100, lineColor, Element.ALIGN_CENTER, -1);
        doc.add(new Chunk(line));
        doc.add(new Paragraph(" "));
    }

    private void renderEducationItem(Document doc, EducationItemDTO edu, Font boldFont, Font bodyFont, Font italicFont) throws DocumentException {
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(100);
        try {
            table.setWidths(new float[]{70f, 30f});
        } catch (DocumentException ignored) {}

        String degreeText = safe(edu.getDegree(), "Degree");
        PdfPCell leftCell = new PdfPCell(new Phrase(degreeText, boldFont));
        leftCell.setBorder(Rectangle.NO_BORDER);
        leftCell.setPadding(0);

        String dates = safe(edu.getStartDate(), "") + (hasText(edu.getEndDate()) ? " - " + edu.getEndDate() : "");
        PdfPCell rightCell = new PdfPCell(new Phrase(dates, italicFont));
        rightCell.setBorder(Rectangle.NO_BORDER);
        rightCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        rightCell.setPadding(0);

        table.addCell(leftCell);
        table.addCell(rightCell);
        table.setSpacingAfter(2);
        doc.add(table);

        String inst = safe(edu.getInstitution(), "") + (hasText(edu.getLocation()) ? " \u2022 " + edu.getLocation() : "");
        if (hasText(edu.getGpa())) {
            inst += "  (Score / GPA: " + edu.getGpa() + ")";
        }
        Paragraph instPara = new Paragraph(inst, italicFont);
        if (hasText(edu.getHighlights())) {
            instPara.setSpacingAfter(2);
            doc.add(instPara);
            Paragraph hlPara = new Paragraph("  \u2022 " + edu.getHighlights(), bodyFont);
            hlPara.setSpacingAfter(6);
            doc.add(hlPara);
        } else {
            instPara.setSpacingAfter(6);
            doc.add(instPara);
        }
    }

    private void renderProjectItem(Document doc, ProjectItemDTO proj, Font boldFont, Font bodyFont, Font italicFont, Color accentColor) throws DocumentException {
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(100);
        try {
            table.setWidths(new float[]{70f, 30f});
        } catch (DocumentException ignored) {}

        String title = safe(proj.getTitle(), "Project");
        if (hasText(proj.getTechStack())) {
            title += "  [" + proj.getTechStack() + "]";
        }
        PdfPCell leftCell = new PdfPCell(new Phrase(title, boldFont));
        leftCell.setBorder(Rectangle.NO_BORDER);
        leftCell.setPadding(0);

        String dates = safe(proj.getStartDate(), "") + (hasText(proj.getEndDate()) ? " - " + proj.getEndDate() : "");
        PdfPCell rightCell = new PdfPCell(new Phrase(dates, italicFont));
        rightCell.setBorder(Rectangle.NO_BORDER);
        rightCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        rightCell.setPadding(0);

        table.addCell(leftCell);
        table.addCell(rightCell);
        table.setSpacingAfter(2);
        doc.add(table);

        if (hasText(proj.getLink())) {
            Paragraph linkPara = new Paragraph("Link: " + proj.getLink(), italicFont);
            linkPara.setSpacingAfter(3);
            doc.add(linkPara);
        }

        if (proj.getBullets() != null) {
            for (String b : proj.getBullets()) {
                if (hasText(b)) {
                    Paragraph bullet = new Paragraph("  \u2022  " + b.trim(), bodyFont);
                    bullet.setSpacingAfter(2);
                    doc.add(bullet);
                }
            }
        }
        doc.add(new Paragraph(" "));
    }

    private void renderExperienceItem(Document doc, ExperienceItemDTO exp, Font boldFont, Font bodyFont, Font italicFont) throws DocumentException {
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(100);
        try {
            table.setWidths(new float[]{70f, 30f});
        } catch (DocumentException ignored) {}

        String role = safe(exp.getRole(), "Role");
        PdfPCell leftCell = new PdfPCell(new Phrase(role, boldFont));
        leftCell.setBorder(Rectangle.NO_BORDER);
        leftCell.setPadding(0);

        String endStr = Boolean.TRUE.equals(exp.getCurrent()) ? "Present" : safe(exp.getEndDate(), "");
        String dates = safe(exp.getStartDate(), "") + (hasText(endStr) ? " - " + endStr : "");
        PdfPCell rightCell = new PdfPCell(new Phrase(dates, italicFont));
        rightCell.setBorder(Rectangle.NO_BORDER);
        rightCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        rightCell.setPadding(0);

        table.addCell(leftCell);
        table.addCell(rightCell);
        table.setSpacingAfter(2);
        doc.add(table);

        String comp = safe(exp.getCompany(), "") + (hasText(exp.getLocation()) ? " \u2022 " + exp.getLocation() : "");
        Paragraph compPara = new Paragraph(comp, italicFont);
        compPara.setSpacingAfter(4);
        doc.add(compPara);

        if (exp.getBullets() != null) {
            for (String b : exp.getBullets()) {
                if (hasText(b)) {
                    Paragraph bullet = new Paragraph("  \u2022  " + b.trim(), bodyFont);
                    bullet.setSpacingAfter(2);
                    doc.add(bullet);
                }
            }
        }
        doc.add(new Paragraph(" "));
    }

    private void renderSkillsSection(Document doc, TechnicalSkillsDTO skills, List<String> softSkills, Font sectionFont, Color lineColor, Font boldFont, Font bodyFont) throws DocumentException {
        boolean hasTech = (skills.getLanguages() != null && !skills.getLanguages().isEmpty()) ||
                          (skills.getFrameworks() != null && !skills.getFrameworks().isEmpty()) ||
                          (skills.getDeveloperTools() != null && !skills.getDeveloperTools().isEmpty()) ||
                          (skills.getDatabases() != null && !skills.getDatabases().isEmpty());
        boolean hasSoft = softSkills != null && !softSkills.isEmpty();

        if (!hasTech && !hasSoft) return;

        addSectionHeader(doc, "TECHNICAL & PROFESSIONAL SKILLS", sectionFont, lineColor);

        if (skills.getLanguages() != null && !skills.getLanguages().isEmpty()) {
            addSkillRow(doc, "Languages: ", String.join(", ", skills.getLanguages()), boldFont, bodyFont);
        }
        if (skills.getFrameworks() != null && !skills.getFrameworks().isEmpty()) {
            addSkillRow(doc, "Frameworks & Libraries: ", String.join(", ", skills.getFrameworks()), boldFont, bodyFont);
        }
        if (skills.getDeveloperTools() != null && !skills.getDeveloperTools().isEmpty()) {
            addSkillRow(doc, "Tools & Platforms: ", String.join(", ", skills.getDeveloperTools()), boldFont, bodyFont);
        }
        if (skills.getDatabases() != null && !skills.getDatabases().isEmpty()) {
            addSkillRow(doc, "Databases: ", String.join(", ", skills.getDatabases()), boldFont, bodyFont);
        }
        if (hasSoft) {
            addSkillRow(doc, "Soft Skills: ", String.join(", ", softSkills), boldFont, bodyFont);
        }
        doc.add(new Paragraph(" "));
    }

    private void addSkillRow(Document doc, String label, String value, Font boldFont, Font bodyFont) throws DocumentException {
        Paragraph p = new Paragraph();
        p.add(new Chunk(label, boldFont));
        p.add(new Chunk(value, bodyFont));
        p.setSpacingAfter(3);
        doc.add(p);
    }

    private void renderCertsAndAchievements(Document doc, ResumeDTO resume, Font sectionFont, Color lineColor, Font boldFont, Font bodyFont, Font italicFont) throws DocumentException {
        boolean hasCerts = resume.getCertifications() != null && !resume.getCertifications().isEmpty();
        boolean hasAch = resume.getAchievements() != null && !resume.getAchievements().isEmpty();

        if (hasCerts) {
            addSectionHeader(doc, "CERTIFICATIONS", sectionFont, lineColor);
            for (CertificationItemDTO cert : resume.getCertifications()) {
                String line = safe(cert.getName(), "Certification");
                if (hasText(cert.getIssuer())) {
                    line += "  \u2022  " + cert.getIssuer();
                }
                if (hasText(cert.getDate())) {
                    line += "  (" + cert.getDate() + ")";
                }
                Paragraph p = new Paragraph("  \u2022  " + line, bodyFont);
                p.setSpacingAfter(3);
                doc.add(p);
            }
        }

        if (hasAch) {
            addSectionHeader(doc, "HONORS & ACHIEVEMENTS", sectionFont, lineColor);
            for (String a : resume.getAchievements()) {
                if (hasText(a)) {
                    Paragraph p = new Paragraph("  \u2022  " + a.trim(), bodyFont);
                    p.setSpacingAfter(3);
                    doc.add(p);
                }
            }
        }
    }

    private List<String> buildContactItems(PersonalInfoDTO info) {
        List<String> list = new ArrayList<>();
        if (hasText(info.getEmail())) list.add(info.getEmail());
        if (hasText(info.getPhone())) list.add(info.getPhone());
        if (hasText(info.getLocation())) list.add(info.getLocation());
        if (hasText(info.getLinkedin())) list.add(info.getLinkedin());
        if (hasText(info.getGithub())) list.add(info.getGithub());
        if (hasText(info.getWebsite())) list.add(info.getWebsite());
        return list;
    }

    private boolean hasText(String str) {
        return str != null && !str.trim().isEmpty();
    }

    private String safe(String val, String fallback) {
        return hasText(val) ? val.trim() : (fallback != null ? fallback.trim() : "");
    }
}
