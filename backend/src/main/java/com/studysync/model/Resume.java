package com.studysync.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDateTime;

@Entity
@Table(name = "resumes", indexes = {
    @Index(name = "idx_resume_user_id", columnList = "user_id"),
    @Index(name = "idx_resume_updated_at", columnList = "updated_at")
})
public class Resume {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @NotBlank
    @Column(nullable = false)
    private String title;

    @Column(name = "template_id", nullable = false)
    private String templateId = "modern-blue";

    @Column(name = "target_role")
    private String targetRole;

    @Column(name = "full_name")
    private String fullName;

    @Column(name = "professional_title")
    private String professionalTitle;

    @Column(name = "contact_email")
    private String email;

    @Column(name = "contact_phone")
    private String phone;

    @Column(name = "location")
    private String location;

    @Column(name = "linkedin_url")
    private String linkedin;

    @Column(name = "github_url")
    private String github;

    @Column(name = "website_url")
    private String website;

    @Column(columnDefinition = "LONGTEXT")
    private String summary = "";

    @Column(name = "education_json", columnDefinition = "LONGTEXT")
    private String educationJson = "[]";

    @Column(name = "technical_skills_json", columnDefinition = "LONGTEXT")
    private String technicalSkillsJson = "{}";

    @Column(name = "soft_skills_json", columnDefinition = "LONGTEXT")
    private String softSkillsJson = "[]";

    @Column(name = "projects_json", columnDefinition = "LONGTEXT")
    private String projectsJson = "[]";

    @Column(name = "experience_json", columnDefinition = "LONGTEXT")
    private String experienceJson = "[]";

    @Column(name = "certifications_json", columnDefinition = "LONGTEXT")
    private String certificationsJson = "[]";

    @Column(name = "achievements_json", columnDefinition = "LONGTEXT")
    private String achievementsJson = "[]";

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt = LocalDateTime.now();

    public Resume() {}

    public Resume(User user, String title, String templateId, String targetRole) {
        this.user = user;
        this.title = title;
        this.templateId = templateId != null ? templateId : "modern-blue";
        this.targetRole = targetRole;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) createdAt = LocalDateTime.now();
        if (updatedAt == null) updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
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

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getProfessionalTitle() {
        return professionalTitle;
    }

    public void setProfessionalTitle(String professionalTitle) {
        this.professionalTitle = professionalTitle;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getLinkedin() {
        return linkedin;
    }

    public void setLinkedin(String linkedin) {
        this.linkedin = linkedin;
    }

    public String getGithub() {
        return github;
    }

    public void setGithub(String github) {
        this.github = github;
    }

    public String getWebsite() {
        return website;
    }

    public void setWebsite(String website) {
        this.website = website;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public String getEducationJson() {
        return educationJson;
    }

    public void setEducationJson(String educationJson) {
        this.educationJson = educationJson;
    }

    public String getTechnicalSkillsJson() {
        return technicalSkillsJson;
    }

    public void setTechnicalSkillsJson(String technicalSkillsJson) {
        this.technicalSkillsJson = technicalSkillsJson;
    }

    public String getSoftSkillsJson() {
        return softSkillsJson;
    }

    public void setSoftSkillsJson(String softSkillsJson) {
        this.softSkillsJson = softSkillsJson;
    }

    public String getProjectsJson() {
        return projectsJson;
    }

    public void setProjectsJson(String projectsJson) {
        this.projectsJson = projectsJson;
    }

    public String getExperienceJson() {
        return experienceJson;
    }

    public void setExperienceJson(String experienceJson) {
        this.experienceJson = experienceJson;
    }

    public String getCertificationsJson() {
        return certificationsJson;
    }

    public void setCertificationsJson(String certificationsJson) {
        this.certificationsJson = certificationsJson;
    }

    public String getAchievementsJson() {
        return achievementsJson;
    }

    public void setAchievementsJson(String achievementsJson) {
        this.achievementsJson = achievementsJson;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
