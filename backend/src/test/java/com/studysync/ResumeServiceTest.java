package com.studysync;

import com.studysync.dto.*;
import com.studysync.exception.ResumeAccessDeniedException;
import com.studysync.model.Resume;
import com.studysync.model.User;
import com.studysync.repository.ResumeRepository;
import com.studysync.repository.UserRepository;
import com.studysync.service.ResumeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class ResumeServiceTest {

    @Autowired
    private ResumeService resumeService;

    @Autowired
    private ResumeRepository resumeRepository;

    @Autowired
    private UserRepository userRepository;

    private User studentRiya;
    private User otherStudent;

    @BeforeEach
    void setUp() {
        studentRiya = userRepository.findByEmail("riya@studysync.edu")
                .orElseGet(() -> userRepository.save(new User("riya@studysync.edu", "Riya Sharma", "test-fixture-pass", "STUDENT")));

        otherStudent = userRepository.findByEmail("other.student@studysync.edu")
                .orElseGet(() -> userRepository.save(new User("other.student@studysync.edu", "Other Student", "test-fixture-pass", "STUDENT")));

        if (resumeService.getResumesForUser(studentRiya).isEmpty()) {
            ResumeDTO seed = new ResumeDTO();
            seed.setTitle("Seed Test Resume");
            seed.setTemplateId("modern-blue");
            seed.setTargetRole("Software Engineer Intern");
            seed.setPersonalInfo(new PersonalInfoDTO("Riya Sharma", "CS Student", "riya@studysync.edu", "+919876543210", "Pune", "", "", ""));
            seed.setSummary("Test fixture resume for automated service verification.");
            resumeService.createResume(seed, studentRiya);
        }
    }

    @Test
    @DisplayName("1. Retrieve resumes belonging to logged-in user")
    void testGetResumesForUser() {
        List<ResumeSummaryDTO> resumes = resumeService.getResumesForUser(studentRiya);
        assertNotNull(resumes);
        assertFalse(resumes.isEmpty(), "Seeded fixture resume should be returned for test user");

        ResumeSummaryDTO first = resumes.get(0);
        assertNotNull(first.getId());
        assertNotNull(first.getTitle());
        assertNotNull(first.getTemplateId());
        assertNotNull(first.getPersonalInfo());
    }

    @Test
    @DisplayName("2. Create and persist new resume in database")
    void testCreateResume() {
        ResumeDTO dto = new ResumeDTO();
        dto.setTitle("Backend Engineer Resume");
        dto.setTemplateId("student-fresher");
        dto.setTargetRole("Java Backend Intern");
        dto.setPersonalInfo(new PersonalInfoDTO("Riya Shrivastava", "Java Developer", "riya@studysync.edu", "+919876543210", "Pune", "", "", ""));
        dto.setSummary("Motivated software developer passionate about high-performance Java APIs.");

        EducationItemDTO edu = new EducationItemDTO("edu-new", "B.Tech CSE", "NIT Pune", "Pune", "2022", "2026", "9.0 CGPA", "Operating Systems");
        dto.setEducation(List.of(edu));

        TechnicalSkillsDTO skills = new TechnicalSkillsDTO(List.of("Java", "Spring Boot"), List.of("React"), List.of("Docker"), List.of("MySQL"));
        dto.setTechnicalSkills(skills);

        ResumeDTO created = resumeService.createResume(dto, studentRiya);

        assertNotNull(created);
        assertNotNull(created.getId());
        assertEquals("Backend Engineer Resume", created.getTitle());
        assertEquals("student-fresher", created.getTemplateId());
        assertEquals(1, created.getEducation().size());
        assertEquals("Java Backend Intern", created.getTargetRole());

        // Verify retrieval from DB
        Resume inDb = resumeRepository.findById(created.getId()).orElse(null);
        assertNotNull(inDb);
        assertEquals(studentRiya.getId(), inDb.getUser().getId());
    }

    @Test
    @DisplayName("3. Update existing resume preserves changes in database")
    void testUpdateResume() {
        List<ResumeSummaryDTO> existing = resumeService.getResumesForUser(studentRiya);
        Long targetId = existing.get(0).getId();

        ResumeDTO toUpdate = resumeService.getResumeById(targetId, studentRiya);
        toUpdate.setTitle("Updated Title for Campus Drive");
        toUpdate.setTemplateId("minimal-professional");
        toUpdate.setSoftSkills(Arrays.asList("Leadership", "Strategic Thinking"));

        ResumeDTO updated = resumeService.updateResume(targetId, toUpdate, studentRiya);

        assertNotNull(updated);
        assertEquals("Updated Title for Campus Drive", updated.getTitle());
        assertEquals("minimal-professional", updated.getTemplateId());
        assertTrue(updated.getSoftSkills().contains("Strategic Thinking"));
    }

    @Test
    @DisplayName("4. Duplicate resume creates an exact clone with '(Copy)' suffix")
    void testDuplicateResume() {
        List<ResumeSummaryDTO> existing = resumeService.getResumesForUser(studentRiya);
        Long targetId = existing.get(0).getId();
        String originalTitle = existing.get(0).getTitle();

        ResumeDTO duplicated = resumeService.duplicateResume(targetId, studentRiya);

        assertNotNull(duplicated);
        assertNotEquals(targetId, duplicated.getId());
        assertEquals(originalTitle + " (Copy)", duplicated.getTitle());
        assertEquals(studentRiya.getId(), resumeRepository.findById(duplicated.getId()).get().getUser().getId());
    }

    @Test
    @DisplayName("5. Delete resume removes it from database")
    void testDeleteResume() {
        ResumeDTO dto = new ResumeDTO();
        dto.setTitle("Temporary Resume for Deletion");
        dto.setPersonalInfo(new PersonalInfoDTO("Temp User", "Dev", "temp@studysync.edu", "", "", "", "", ""));
        ResumeDTO created = resumeService.createResume(dto, studentRiya);

        Long createdId = created.getId();
        assertTrue(resumeRepository.existsById(createdId));

        resumeService.deleteResume(createdId, studentRiya);

        assertFalse(resumeRepository.existsById(createdId));
    }

    @Test
    @DisplayName("6. Security: User cannot fetch, update, duplicate, or delete another user's resume")
    void testOwnershipEnforcement() {
        List<ResumeSummaryDTO> riyaResumes = resumeService.getResumesForUser(studentRiya);
        Long riyaResumeId = riyaResumes.get(0).getId();

        // 1. Other student tries to fetch Riya's resume
        assertThrows(ResumeAccessDeniedException.class, () -> {
            resumeService.getResumeById(riyaResumeId, otherStudent);
        });

        // 2. Other student tries to update Riya's resume
        ResumeDTO maliciousUpdate = new ResumeDTO();
        maliciousUpdate.setTitle("Hacked Title");
        assertThrows(ResumeAccessDeniedException.class, () -> {
            resumeService.updateResume(riyaResumeId, maliciousUpdate, otherStudent);
        });

        // 3. Other student tries to duplicate Riya's resume
        assertThrows(ResumeAccessDeniedException.class, () -> {
            resumeService.duplicateResume(riyaResumeId, otherStudent);
        });

        // 4. Other student tries to delete Riya's resume
        assertThrows(ResumeAccessDeniedException.class, () -> {
            resumeService.deleteResume(riyaResumeId, otherStudent);
        });
    }
}
