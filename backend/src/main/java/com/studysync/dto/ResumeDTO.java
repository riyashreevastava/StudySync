package com.studysync.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ResumeDTO {

    private Long id;

    @NotBlank(message = "Resume title is required")
    private String title;

    private String templateId = "modern-blue";
    private String targetRole;
    private LocalDateTime updatedAt;

    @NotNull(message = "Personal Information is required")
    @Valid
    private PersonalInfoDTO personalInfo = new PersonalInfoDTO();

    private String summary = "";
    private List<EducationItemDTO> education = new ArrayList<>();
    private TechnicalSkillsDTO technicalSkills = new TechnicalSkillsDTO();
    private List<String> softSkills = new ArrayList<>();
    private List<ProjectItemDTO> projects = new ArrayList<>();
    private List<ExperienceItemDTO> experience = new ArrayList<>();
    private List<CertificationItemDTO> certifications = new ArrayList<>();
    private List<String> achievements = new ArrayList<>();

    public ResumeDTO() {}

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getTemplateId() {
        return templateId;
    }

    public void setTemplateId(String templateId) {
        this.templateId = templateId != null ? templateId : "modern-blue";
    }

    public String getTargetRole() {
        return targetRole;
    }

    public void setTargetRole(String targetRole) {
        this.targetRole = targetRole;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public PersonalInfoDTO getPersonalInfo() {
        return personalInfo;
    }

    public void setPersonalInfo(PersonalInfoDTO personalInfo) {
        this.personalInfo = personalInfo != null ? personalInfo : new PersonalInfoDTO();
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary != null ? summary : "";
    }

    public List<EducationItemDTO> getEducation() {
        return education;
    }

    public void setEducation(List<EducationItemDTO> education) {
        this.education = education != null ? education : new ArrayList<>();
    }

    public TechnicalSkillsDTO getTechnicalSkills() {
        return technicalSkills;
    }

    public void setTechnicalSkills(TechnicalSkillsDTO technicalSkills) {
        this.technicalSkills = technicalSkills != null ? technicalSkills : new TechnicalSkillsDTO();
    }

    public List<String> getSoftSkills() {
        return softSkills;
    }

    public void setSoftSkills(List<String> softSkills) {
        this.softSkills = softSkills != null ? softSkills : new ArrayList<>();
    }

    public List<ProjectItemDTO> getProjects() {
        return projects;
    }

    public void setProjects(List<ProjectItemDTO> projects) {
        this.projects = projects != null ? projects : new ArrayList<>();
    }

    public List<ExperienceItemDTO> getExperience() {
        return experience;
    }

    public void setExperience(List<ExperienceItemDTO> experience) {
        this.experience = experience != null ? experience : new ArrayList<>();
    }

    public List<CertificationItemDTO> getCertifications() {
        return certifications;
    }

    public void setCertifications(List<CertificationItemDTO> certifications) {
        this.certifications = certifications != null ? certifications : new ArrayList<>();
    }

    public List<String> getAchievements() {
        return achievements;
    }

    public void setAchievements(List<String> achievements) {
        this.achievements = achievements != null ? achievements : new ArrayList<>();
    }
}
