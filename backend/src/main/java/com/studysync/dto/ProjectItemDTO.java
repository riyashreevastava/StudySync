package com.studysync.dto;

import java.util.ArrayList;
import java.util.List;

public class ProjectItemDTO {
    private String id;
    private String title;
    private String description;
    private String problemStatement;
    private String techStack;
    private String role;
    private String link;
    private String githubUrl;
    private String liveDemoUrl;
    private String startDate;
    private String endDate;
    private List<String> bullets = new ArrayList<>();

    public ProjectItemDTO() {}

    public ProjectItemDTO(String id, String title, String techStack, String link, String startDate, String endDate, List<String> bullets) {
        this.id = id;
        this.title = title;
        this.techStack = techStack;
        this.link = link;
        this.githubUrl = link;
        this.startDate = startDate;
        this.endDate = endDate;
        this.bullets = bullets != null ? bullets : new ArrayList<>();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getProblemStatement() {
        return problemStatement;
    }

    public void setProblemStatement(String problemStatement) {
        this.problemStatement = problemStatement;
    }

    public String getTechStack() {
        return techStack;
    }

    public void setTechStack(String techStack) {
        this.techStack = techStack;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getLink() {
        if (link != null && !link.isBlank()) return link;
        return githubUrl != null && !githubUrl.isBlank() ? githubUrl : liveDemoUrl;
    }

    public void setLink(String link) {
        this.link = link;
    }

    public String getGithubUrl() {
        if (githubUrl != null && !githubUrl.isBlank()) return githubUrl;
        return link;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
        if (this.link == null || this.link.isBlank()) {
            this.link = githubUrl;
        }
    }

    public String getLiveDemoUrl() {
        return liveDemoUrl;
    }

    public void setLiveDemoUrl(String liveDemoUrl) {
        this.liveDemoUrl = liveDemoUrl;
    }

    public String getStartDate() {
        return startDate;
    }

    public void setStartDate(String startDate) {
        this.startDate = startDate;
    }

    public String getEndDate() {
        return endDate;
    }

    public void setEndDate(String endDate) {
        this.endDate = endDate;
    }

    public List<String> getBullets() {
        return bullets;
    }

    public void setBullets(List<String> bullets) {
        this.bullets = bullets != null ? bullets : new ArrayList<>();
    }
}
