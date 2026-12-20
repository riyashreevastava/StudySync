package com.studysync.dto;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ProfileDTO {
    private Long id;
    private String fullName;
    private String email;
    private String role;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private String headline;
    private String phone;
    private String location;
    private String avatarUrl;
    private String careerObjective = "";
    private String professionalSummary = "";
    private String linkedin;
    private String github;
    private String portfolio;
    private String otherLinks;

    private List<EducationItemDTO> education = new ArrayList<>();
    private TechnicalSkillsDTO technicalSkills = new TechnicalSkillsDTO();
    private List<String> softSkills = new ArrayList<>();
    private List<ProjectItemDTO> projects = new ArrayList<>();
    private List<ExperienceItemDTO> experience = new ArrayList<>();
    private List<CertificationItemDTO> certifications = new ArrayList<>();
    private List<ProfileAchievementDTO> achievements = new ArrayList<>();

    public ProfileDTO() {}

    public ProfileDTO(Long id, String fullName, String email, String role, LocalDateTime createdAt) {
        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.role = role;
        this.createdAt = createdAt;
        this.updatedAt = createdAt;
    }

    // Record-compatibility accessors
    public Long id() { return id; }
    public String fullName() { return fullName; }
    public String email() { return email; }
    public String role() { return role; }
    public LocalDateTime createdAt() { return createdAt; }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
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

    public List<ProfileAchievementDTO> getAchievements() {
        return achievements;
    }

    public void setAchievements(List<ProfileAchievementDTO> achievements) {
        this.achievements = achievements != null ? achievements : new ArrayList<>();
    }
}
