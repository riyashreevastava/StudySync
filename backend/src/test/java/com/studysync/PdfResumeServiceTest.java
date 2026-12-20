package com.studysync;

import com.studysync.dto.*;
import com.studysync.service.PdfResumeService;
import com.lowagie.text.pdf.PdfReader;
import com.lowagie.text.pdf.parser.PdfTextExtractor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.io.ByteArrayInputStream;

import static org.junit.jupiter.api.Assertions.*;

public class PdfResumeServiceTest {

    private PdfResumeService pdfResumeService;

    @BeforeEach
    void setUp() {
        pdfResumeService = new PdfResumeService();
    }

    private ResumeDTO buildSampleResume(String templateId) {
        ResumeDTO dto = new ResumeDTO();
        dto.setId(1L);
        dto.setTitle("Software Engineer Resume");
        dto.setTemplateId(templateId);
        dto.setTargetRole("Full Stack Developer");

        PersonalInfoDTO info = new PersonalInfoDTO();
        info.setFullName("Riya Sharma");
        info.setTitle("Full Stack Developer & AI Enthusiast");
        info.setEmail("riya@studysync.edu");
        info.setPhone("+91 98765 43210");
        info.setLocation("Bangalore, India");
        info.setLinkedin("linkedin.com/in/riyasharma");
        info.setGithub("github.com/riyasharma");
        info.setWebsite("riyasharma.dev");
        dto.setPersonalInfo(info);

        dto.setSummary("High-achieving computer science student with hands-on full-stack engineering skills.");

        EducationItemDTO edu = new EducationItemDTO(
                "edu-1", "B.Tech in Computer Science & Engineering", "National Institute of Technology",
                "Bangalore, India", "2021", "2025", "9.4 / 10.0", "Dean's List 2022-2024"
        );
        dto.setEducation(Collections.singletonList(edu));

        TechnicalSkillsDTO skills = new TechnicalSkillsDTO(
                Arrays.asList("Java", "JavaScript", "TypeScript", "Python"),
                Arrays.asList("Spring Boot", "React.js", "Node.js", "Tailwind CSS"),
                Arrays.asList("Git", "Docker", "Postman", "Maven"),
                Arrays.asList("MySQL", "PostgreSQL", "Redis")
        );
        dto.setTechnicalSkills(skills);
        dto.setSoftSkills(Arrays.asList("Problem Solving", "Team Collaboration", "Agile"));

        ProjectItemDTO proj = new ProjectItemDTO(
                "proj-1", "StudySync Platform", "React, Spring Boot, MySQL",
                "https://github.com/studysync", "Jan 2026", "Present",
                Arrays.asList("Built responsive academic workspace", "Designed REST APIs with 99.9% uptime")
        );
        dto.setProjects(Collections.singletonList(proj));

        ExperienceItemDTO exp = new ExperienceItemDTO(
                "exp-1", "Full Stack Intern", "Tech Innovations Ltd.",
                "Bangalore, India", "Jun 2025", "Aug 2025", false,
                Arrays.asList("Architected microservices", "Refactored UI components")
        );
        dto.setExperience(Collections.singletonList(exp));

        CertificationItemDTO cert = new CertificationItemDTO(
                "cert-1", "AWS Certified Cloud Practitioner", "Amazon Web Services", "2025", "https://aws.amazon.com"
        );
        dto.setCertifications(Collections.singletonList(cert));
        dto.setAchievements(Arrays.asList("1st Place - University Hackathon 2024", "National Merit Scholar"));

        return dto;
    }

    @Test
    void generateResumePdf_modernBlue_generatesNonEmptyPdf() {
        ResumeDTO dto = buildSampleResume("modern-blue");
        byte[] pdf = pdfResumeService.generateResumePdf(dto);

        assertNotNull(pdf);
        assertTrue(pdf.length > 500, "PDF byte array should be non-trivial");

        // Verify PDF Magic Bytes (%PDF-)
        String header = new String(Arrays.copyOfRange(pdf, 0, 5));
        assertEquals("%PDF-", header, "Generated file must start with PDF magic bytes");
        assertReadableContent(pdf);
    }

    @Test
    void generateResumePdf_minimalProfessional_generatesValidPdf() {
        ResumeDTO dto = buildSampleResume("minimal-professional");
        byte[] pdf = pdfResumeService.generateResumePdf(dto);

        assertNotNull(pdf);
        assertTrue(pdf.length > 500);
        String header = new String(Arrays.copyOfRange(pdf, 0, 5));
        assertEquals("%PDF-", header);
        assertReadableContent(pdf);
    }

    @Test
    void generateResumePdf_studentFresher_generatesValidPdf() {
        ResumeDTO dto = buildSampleResume("student-fresher");
        byte[] pdf = pdfResumeService.generateResumePdf(dto);

        assertNotNull(pdf);
        assertTrue(pdf.length > 500);
        String header = new String(Arrays.copyOfRange(pdf, 0, 5));
        assertEquals("%PDF-", header);
        assertReadableContent(pdf);
    }

    @Test
    void generateResumePdf_nullResume_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> pdfResumeService.generateResumePdf(null));
    }

    @Test
    void generateResumePdf_emptySections_doesNotThrow() {
        ResumeDTO emptyDto = new ResumeDTO();
        emptyDto.setTitle("Empty Resume");
        emptyDto.setPersonalInfo(new PersonalInfoDTO("John Doe", null, "john@example.com", null, null, null, null, null));

        byte[] pdf = pdfResumeService.generateResumePdf(emptyDto);
        assertNotNull(pdf);
        assertTrue(pdf.length > 0);
    }

    private void assertReadableContent(byte[] pdf) {
        try {
            PdfReader reader = new PdfReader(new ByteArrayInputStream(pdf));
            StringBuilder textBuilder = new StringBuilder();
            PdfTextExtractor extractor = new PdfTextExtractor(reader);
            for (int page = 1; page <= reader.getNumberOfPages(); page++) textBuilder.append(extractor.getTextFromPage(page)).append(' ');
            reader.close();
            String normalized = textBuilder.toString().replaceAll("\\s+", " ").toLowerCase(java.util.Locale.ROOT);
            assertTrue(normalized.contains("riya sharma"), normalized);
            assertTrue(normalized.contains("aws certified cloud practitioner"), normalized);
            assertTrue(normalized.contains("national merit scholar"), normalized);
        } catch (Exception e) {
            fail("PDF should contain extractable resume text", e);
        }
    }
}
