package com.studysync.dto;

import jakarta.validation.constraints.Size;
import java.util.ArrayList;
import java.util.List;

public class ProfileUpdateDTO {

    @Size(min = 2, max = 100, message = "Full name must be between 2 and 100 characters")
    private String fullName;

    private String headline;
    private String phone;
    private String location;
    private String avatarUrl;
    private String careerObjective;
    private String professionalSummary;
    private String linkedin;
    private String github;
    private String portfolio;
    private String otherLinks;

    private List<EducationItemDTO> education;
    private TechnicalSkillsDTO technicalSkills;
    private List<String> softSkills;
    private List<ProjectItemDTO> projects;
    private List<ExperienceItemDTO> experience;
    private List<CertificationItemDTO> certifications;
    private List<ProfileAchievementDTO> achievements;

    public ProfileUpdateDTO() {}

    public ProfileUpdateDTO(String fullName) {
        this.fullName = fullName;
    }

    // Record-compatibility accessor
    public String fullName() {
        return fullName;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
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
        this.careerObjective = careerObjective;
    }

    public String getProfessionalSummary() {
        return professionalSummary;
    }

    public void setProfessionalSummary(String professionalSummary) {
        this.professionalSummary = professionalSummary;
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
        this.education = education;
    }

    public TechnicalSkillsDTO getTechnicalSkills() {
        return technicalSkills;
    }

    public void setTechnicalSkills(TechnicalSkillsDTO technicalSkills) {
        this.technicalSkills = technicalSkills;
    }

    public List<String> getSoftSkills() {
        return softSkills;
    }

    public void setSoftSkills(List<String> softSkills) {
        this.softSkills = softSkills;
    }

    public List<ProjectItemDTO> getProjects() {
        return projects;
    }

    public void setProjects(List<ProjectItemDTO> projects) {
        this.projects = projects;
    }

    public List<ExperienceItemDTO> getExperience() {
        return experience;
    }

    public void setExperience(List<ExperienceItemDTO> experience) {
        this.experience = experience;
    }

    public List<CertificationItemDTO> getCertifications() {
        return certifications;
    }

    public void setCertifications(List<CertificationItemDTO> certifications) {
        this.certifications = certifications;
    }

    public List<ProfileAchievementDTO> getAchievements() {
        return achievements;
    }

    public void setAchievements(List<ProfileAchievementDTO> achievements) {
        this.achievements = achievements;
    }
}
