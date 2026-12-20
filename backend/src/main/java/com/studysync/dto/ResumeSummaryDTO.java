package com.studysync.dto;

import java.time.LocalDateTime;

public class ResumeSummaryDTO {
    private Long id;
    private String title;
    private String templateId;
    private String targetRole;
    private LocalDateTime updatedAt;
    private PersonalInfoDTO personalInfo;
    private Integer educationCount = 0;
    private Integer projectsCount = 0;
    private Integer experienceCount = 0;

    public ResumeSummaryDTO() {}

    public ResumeSummaryDTO(Long id, String title, String templateId, String targetRole, LocalDateTime updatedAt, PersonalInfoDTO personalInfo, Integer educationCount, Integer projectsCount, Integer experienceCount) {
        this.id = id;
        this.title = title;
        this.templateId = templateId;
        this.targetRole = targetRole;
        this.updatedAt = updatedAt;
        this.personalInfo = personalInfo;
        this.educationCount = educationCount;
        this.projectsCount = projectsCount;
        this.experienceCount = experienceCount;
    }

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
        this.templateId = templateId;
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
        this.personalInfo = personalInfo;
    }

    public Integer getEducationCount() {
        return educationCount;
    }

    public void setEducationCount(Integer educationCount) {
        this.educationCount = educationCount;
    }

    public Integer getProjectsCount() {
        return projectsCount;
    }

    public void setProjectsCount(Integer projectsCount) {
        this.projectsCount = projectsCount;
    }

    public Integer getExperienceCount() {
        return experienceCount;
    }

    public void setExperienceCount(Integer experienceCount) {
        this.experienceCount = experienceCount;
    }
}
