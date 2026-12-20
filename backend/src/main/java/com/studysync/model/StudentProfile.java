package com.studysync.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(
    name = "student_profiles",
    uniqueConstraints = @UniqueConstraint(name = "uk_student_profile_user", columnNames = "user_id"),
    indexes = {
        @Index(name = "idx_student_profile_user_id", columnList = "user_id"),
        @Index(name = "idx_student_profile_updated_at", columnList = "updated_at")
    }
)
public class StudentProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "headline")
    private String headline;

    @Column(name = "phone")
    private String phone;

    @Column(name = "location")
    private String location;

    @Column(name = "avatar_url")
    private String avatarUrl;

    @Column(name = "career_objective", columnDefinition = "LONGTEXT")
    private String careerObjective = "";

    @Column(name = "professional_summary", columnDefinition = "LONGTEXT")
    private String professionalSummary = "";

    @Column(name = "linkedin")
    private String linkedin;

    @Column(name = "github")
    private String github;

    @Column(name = "portfolio")
    private String portfolio;

    @Column(name = "other_links")
    private String otherLinks;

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

    public StudentProfile() {}

    public StudentProfile(User user) {
        this.user = user;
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
        this.updatedAt = LocalDateTime.now();
    }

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

    public String getHeadline() {
        return headline;
    }

    public void setHeadline(String headline) {
        this.headline = headline;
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

    public String getAvatarUrl() {
        return avatarUrl;
    }

    public void setAvatarUrl(String avatarUrl) {
        this.avatarUrl = avatarUrl;
    }

    public String getCareerObjective() {
        return careerObjective;
    }

    public void setCareerObjective(String careerObjective) {
        this.careerObjective = careerObjective != null ? careerObjective : "";
    }

    public String getProfessionalSummary() {
        return professionalSummary;
    }

    public void setProfessionalSummary(String professionalSummary) {
        this.professionalSummary = professionalSummary != null ? professionalSummary : "";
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

    public String getPortfolio() {
        return portfolio;
    }

    public void setPortfolio(String portfolio) {
        this.portfolio = portfolio;
    }

    public String getOtherLinks() {
        return otherLinks;
    }

    public void setOtherLinks(String otherLinks) {
        this.otherLinks = otherLinks;
    }

    public String getEducationJson() {
        return educationJson;
    }

    public void setEducationJson(String educationJson) {
        this.educationJson = educationJson != null ? educationJson : "[]";
    }

    public String getTechnicalSkillsJson() {
        return technicalSkillsJson;
    }

    public void setTechnicalSkillsJson(String technicalSkillsJson) {
        this.technicalSkillsJson = technicalSkillsJson != null ? technicalSkillsJson : "{}";
    }

    public String getSoftSkillsJson() {
        return softSkillsJson;
    }

    public void setSoftSkillsJson(String softSkillsJson) {
        this.softSkillsJson = softSkillsJson != null ? softSkillsJson : "[]";
    }

    public String getProjectsJson() {
        return projectsJson;
    }

    public void setProjectsJson(String projectsJson) {
        this.projectsJson = projectsJson != null ? projectsJson : "[]";
    }

    public String getExperienceJson() {
        return experienceJson;
    }

    public void setExperienceJson(String experienceJson) {
        this.experienceJson = experienceJson != null ? experienceJson : "[]";
    }

    public String getCertificationsJson() {
        return certificationsJson;
    }

    public void setCertificationsJson(String certificationsJson) {
        this.certificationsJson = certificationsJson != null ? certificationsJson : "[]";
    }

    public String getAchievementsJson() {
        return achievementsJson;
    }

    public void setAchievementsJson(String achievementsJson) {
        this.achievementsJson = achievementsJson != null ? achievementsJson : "[]";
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
