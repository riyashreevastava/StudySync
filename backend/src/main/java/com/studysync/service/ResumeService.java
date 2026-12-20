package com.studysync.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.studysync.dto.*;
import com.studysync.exception.ResumeAccessDeniedException;
import com.studysync.model.Resume;
import com.studysync.model.User;
import com.studysync.repository.ResumeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ResumeService {

    private static final Set<String> TEMPLATE_IDS = Set.of("modern-blue", "minimal-professional", "student-fresher");

    private final ResumeRepository resumeRepository;
    private final ObjectMapper objectMapper;
    private final ProfileService profileService;

    public ResumeService(ResumeRepository resumeRepository, ObjectMapper objectMapper, ProfileService profileService) {
        this.resumeRepository = resumeRepository;
        this.objectMapper = objectMapper;
        this.profileService = profileService;
    }

    /**
     * Create a pre-populated ResumeDTO initialized directly from the student's profile.
     */
    @Transactional(readOnly = true)
    public ResumeDTO createResumeFromProfile(User user, String templateId) {
        if (user == null) {
            throw new SecurityException("Authentication required.");
        }
        ProfileDTO profile = profileService.get(user);
        ResumeDTO dto = new ResumeDTO();
        String title = profile.getFullName() != null && !profile.getFullName().isBlank()
                ? profile.getFullName() + " — Resume"
                : "My Resume";
        dto.setTitle(title);
        dto.setTemplateId(templateId != null && !templateId.isBlank() ? templateId : "modern-blue");
        dto.setTargetRole(profile.getHeadline() != null && !profile.getHeadline().isBlank()
                ? profile.getHeadline()
                : "Software Developer");

        PersonalInfoDTO p = new PersonalInfoDTO();
        p.setFullName(profile.getFullName());
        p.setTitle(profile.getHeadline());
        p.setEmail(profile.getEmail());
        p.setPhone(profile.getPhone());
        p.setLocation(profile.getLocation());
        p.setLinkedin(profile.getLinkedin());
        p.setGithub(profile.getGithub());
        p.setWebsite(profile.getPortfolio());
        p.setAvatarUrl(profile.getAvatarUrl());
        p.setCareerObjective(profile.getCareerObjective());
        p.setSummary(profile.getProfessionalSummary());
        p.setOtherLinks(profile.getOtherLinks());
        dto.setPersonalInfo(p);

        String summary = "";
        if (profile.getProfessionalSummary() != null && !profile.getProfessionalSummary().isBlank()) {
            summary = profile.getProfessionalSummary();
        } else if (profile.getCareerObjective() != null && !profile.getCareerObjective().isBlank()) {
            summary = profile.getCareerObjective();
        }
        dto.setSummary(summary);

        dto.setEducation(profile.getEducation() != null ? new ArrayList<>(profile.getEducation()) : new ArrayList<>());
        dto.setTechnicalSkills(profile.getTechnicalSkills() != null ? profile.getTechnicalSkills() : new TechnicalSkillsDTO());
        dto.setSoftSkills(profile.getSoftSkills() != null ? new ArrayList<>(profile.getSoftSkills()) : new ArrayList<>());
        dto.setProjects(profile.getProjects() != null ? new ArrayList<>(profile.getProjects()) : new ArrayList<>());
        dto.setExperience(profile.getExperience() != null ? new ArrayList<>(profile.getExperience()) : new ArrayList<>());
        dto.setCertifications(profile.getCertifications() != null ? new ArrayList<>(profile.getCertifications()) : new ArrayList<>());

        List<String> achievements = new ArrayList<>();
        if (profile.getAchievements() != null) {
            for (ProfileAchievementDTO a : profile.getAchievements()) {
                String line = a.getTitle();
                if (a.getCategory() != null && !a.getCategory().isBlank()) {
                    line = "[" + a.getCategory() + "] " + line;
                }
                if (a.getDescription() != null && !a.getDescription().isBlank()) {
                    line += " — " + a.getDescription();
                }
                achievements.add(line);
            }
        }
        dto.setAchievements(achievements);
        return dto;
    }

    /**
     * 1. Retrieve all saved resumes belonging to the authenticated user.
     */
    @Transactional(readOnly = true)
    public List<ResumeSummaryDTO> getResumesForUser(User user) {
        if (user == null) {
            throw new SecurityException("Authentication required to access resumes.");
        }

        List<Resume> list = resumeRepository.findByUserIdOrderByUpdatedAtDesc(user.getId());
        return list.stream().map(this::toSummaryDTO).collect(Collectors.toList());
    }

    /**
     * 2. Retrieve a specific resume by ID with strict ownership validation.
     */
    @Transactional(readOnly = true)
    public ResumeDTO getResumeById(Long id, User user) {
        if (user == null) {
            throw new SecurityException("Authentication required.");
        }

        Resume resume = resumeRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Resume not found with id: " + id));

        validateOwnership(resume, user);
        return toDTO(resume);
    }

    /**
     * 3. Create a new resume for the authenticated user.
     */
    @Transactional
    public ResumeDTO createResume(ResumeDTO req, User user) {
        if (user == null) {
            throw new SecurityException("Authentication required.");
        }

        Resume resume = new Resume();
        resume.setUser(user);
        applyDtoToEntity(req, resume);
        resume.setCreatedAt(LocalDateTime.now());
        resume.setUpdatedAt(LocalDateTime.now());

        resume = resumeRepository.save(resume);
        return toDTO(resume);
    }

    /**
     * 4. Update an existing resume with strict ownership enforcement.
     */
    @Transactional
    public ResumeDTO updateResume(Long id, ResumeDTO req, User user) {
        if (user == null) {
            throw new SecurityException("Authentication required.");
        }

        Resume resume = resumeRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Resume not found with id: " + id));

        validateOwnership(resume, user);
        applyDtoToEntity(req, resume);
        resume.setUpdatedAt(LocalDateTime.now());

        resume = resumeRepository.save(resume);
        return toDTO(resume);
    }

    /**
     * 5. Duplicate an existing resume for the authenticated user.
     */
    @Transactional
    public ResumeDTO duplicateResume(Long id, User user) {
        if (user == null) {
            throw new SecurityException("Authentication required.");
        }

        Resume source = resumeRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Resume not found with id: " + id));

        validateOwnership(source, user);

        Resume cloned = new Resume();
        cloned.setUser(user);
        cloned.setTitle(source.getTitle() + " (Copy)");
        cloned.setTemplateId(source.getTemplateId());
        cloned.setTargetRole(source.getTargetRole());
        cloned.setFullName(source.getFullName());
        cloned.setProfessionalTitle(source.getProfessionalTitle());
        cloned.setEmail(source.getEmail());
        cloned.setPhone(source.getPhone());
        cloned.setLocation(source.getLocation());
        cloned.setLinkedin(source.getLinkedin());
        cloned.setGithub(source.getGithub());
        cloned.setWebsite(source.getWebsite());
        cloned.setSummary(source.getSummary());
        cloned.setEducationJson(source.getEducationJson());
        cloned.setTechnicalSkillsJson(source.getTechnicalSkillsJson());
        cloned.setSoftSkillsJson(source.getSoftSkillsJson());
        cloned.setProjectsJson(source.getProjectsJson());
        cloned.setExperienceJson(source.getExperienceJson());
        cloned.setCertificationsJson(source.getCertificationsJson());
        cloned.setAchievementsJson(source.getAchievementsJson());
        cloned.setCreatedAt(LocalDateTime.now());
        cloned.setUpdatedAt(LocalDateTime.now());

        cloned = resumeRepository.save(cloned);
        return toDTO(cloned);
    }

    /**
     * 6. Delete a resume with strict ownership enforcement.
     */
    @Transactional
    public void deleteResume(Long id, User user) {
        if (user == null) {
            throw new SecurityException("Authentication required.");
        }

        Resume resume = resumeRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Resume not found with id: " + id));

        validateOwnership(resume, user);
        resumeRepository.delete(resume);
    }

    /**
     * Helper to validate that the entity belongs to the requesting user.
     */
    private void validateOwnership(Resume resume, User user) {
        if (resume.getUser() == null || !resume.getUser().getId().equals(user.getId())) {
            throw new ResumeAccessDeniedException("Access denied: You do not own this resume.");
        }
    }

    /**
     * Map DTO fields to JPA Entity and serialize JSON sections.
     */
    private void applyDtoToEntity(ResumeDTO dto, Resume entity) {
        String templateId = dto.getTemplateId() == null ? "modern-blue" : dto.getTemplateId().trim();
        if (!TEMPLATE_IDS.contains(templateId)) throw new IllegalArgumentException("Choose a supported resume template.");
        entity.setTitle(dto.getTitle() != null && !dto.getTitle().isBlank() ? dto.getTitle().trim() : "Untitled Resume");
        entity.setTemplateId(templateId);
        entity.setTargetRole(dto.getTargetRole());

        PersonalInfoDTO p = dto.getPersonalInfo() != null ? dto.getPersonalInfo() : new PersonalInfoDTO();
        entity.setFullName(p.getFullName());
        entity.setProfessionalTitle(p.getTitle());
        entity.setEmail(p.getEmail());
        entity.setPhone(p.getPhone());
        entity.setLocation(p.getLocation());
        entity.setLinkedin(p.getLinkedin());
        entity.setGithub(p.getGithub());
        entity.setWebsite(p.getWebsite());

        entity.setSummary(dto.getSummary() != null ? dto.getSummary() : "");

        try {
            entity.setEducationJson(objectMapper.writeValueAsString(dto.getEducation() != null ? dto.getEducation() : Collections.emptyList()));
            entity.setTechnicalSkillsJson(objectMapper.writeValueAsString(dto.getTechnicalSkills() != null ? dto.getTechnicalSkills() : new TechnicalSkillsDTO()));
            entity.setSoftSkillsJson(objectMapper.writeValueAsString(dto.getSoftSkills() != null ? dto.getSoftSkills() : Collections.emptyList()));
            entity.setProjectsJson(objectMapper.writeValueAsString(dto.getProjects() != null ? dto.getProjects() : Collections.emptyList()));
            entity.setExperienceJson(objectMapper.writeValueAsString(dto.getExperience() != null ? dto.getExperience() : Collections.emptyList()));
            entity.setCertificationsJson(objectMapper.writeValueAsString(dto.getCertifications() != null ? dto.getCertifications() : Collections.emptyList()));
            entity.setAchievementsJson(objectMapper.writeValueAsString(dto.getAchievements() != null ? dto.getAchievements() : Collections.emptyList()));
        } catch (Exception e) {
            throw new RuntimeException("Error serializing resume sections to JSON: " + e.getMessage(), e);
        }
    }

    /**
     * Map Entity to Full DTO.
     */
    public ResumeDTO toDTO(Resume r) {
        ResumeDTO dto = new ResumeDTO();
        dto.setId(r.getId());
        dto.setTitle(r.getTitle());
        dto.setTemplateId(r.getTemplateId());
        dto.setTargetRole(r.getTargetRole());
        dto.setUpdatedAt(r.getUpdatedAt());

        PersonalInfoDTO p = new PersonalInfoDTO(
                r.getFullName(),
                r.getProfessionalTitle(),
                r.getEmail(),
                r.getPhone(),
                r.getLocation(),
                r.getLinkedin(),
                r.getGithub(),
                r.getWebsite()
        );
        dto.setPersonalInfo(p);
        dto.setSummary(r.getSummary() != null ? r.getSummary() : "");

        try {
            if (r.getEducationJson() != null && !r.getEducationJson().isBlank()) {
                dto.setEducation(objectMapper.readerForListOf(EducationItemDTO.class).readValue(r.getEducationJson()));
            }
            if (r.getTechnicalSkillsJson() != null && !r.getTechnicalSkillsJson().isBlank()) {
                dto.setTechnicalSkills(objectMapper.readValue(r.getTechnicalSkillsJson(), TechnicalSkillsDTO.class));
            }
            if (r.getSoftSkillsJson() != null && !r.getSoftSkillsJson().isBlank()) {
                dto.setSoftSkills(objectMapper.readerForListOf(String.class).readValue(r.getSoftSkillsJson()));
            }
            if (r.getProjectsJson() != null && !r.getProjectsJson().isBlank()) {
                dto.setProjects(objectMapper.readerForListOf(ProjectItemDTO.class).readValue(r.getProjectsJson()));
            }
            if (r.getExperienceJson() != null && !r.getExperienceJson().isBlank()) {
                dto.setExperience(objectMapper.readerForListOf(ExperienceItemDTO.class).readValue(r.getExperienceJson()));
            }
            if (r.getCertificationsJson() != null && !r.getCertificationsJson().isBlank()) {
                dto.setCertifications(objectMapper.readerForListOf(CertificationItemDTO.class).readValue(r.getCertificationsJson()));
            }
            if (r.getAchievementsJson() != null && !r.getAchievementsJson().isBlank()) {
                dto.setAchievements(objectMapper.readerForListOf(String.class).readValue(r.getAchievementsJson()));
            }
        } catch (Exception e) {
            throw new IllegalStateException("Saved resume content could not be read. Please contact support.", e);
        }

        return dto;
    }

    /**
     * Map Entity to Summary DTO for card listings.
     */
    public ResumeSummaryDTO toSummaryDTO(Resume r) {
        PersonalInfoDTO p = new PersonalInfoDTO(
                r.getFullName(),
                r.getProfessionalTitle(),
                r.getEmail(),
                r.getPhone(),
                r.getLocation(),
                r.getLinkedin(),
                r.getGithub(),
                r.getWebsite()
        );

        int eduCount = 0;
        int projCount = 0;
        int expCount = 0;

        try {
            if (r.getEducationJson() != null && !r.getEducationJson().isBlank()) {
                List<?> list = objectMapper.readValue(r.getEducationJson(), List.class);
                eduCount = list.size();
            }
            if (r.getProjectsJson() != null && !r.getProjectsJson().isBlank()) {
                List<?> list = objectMapper.readValue(r.getProjectsJson(), List.class);
                projCount = list.size();
            }
            if (r.getExperienceJson() != null && !r.getExperienceJson().isBlank()) {
                List<?> list = objectMapper.readValue(r.getExperienceJson(), List.class);
                expCount = list.size();
            }
        } catch (Exception e) {
            throw new IllegalStateException("Saved resume summary could not be read. Please contact support.", e);
        }

        return new ResumeSummaryDTO(
                r.getId(),
                r.getTitle(),
                r.getTemplateId(),
                r.getTargetRole(),
                r.getUpdatedAt(),
                p,
                eduCount,
                projCount,
                expCount
        );
    }
}
