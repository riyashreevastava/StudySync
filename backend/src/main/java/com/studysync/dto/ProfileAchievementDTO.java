package com.studysync.dto;

public class ProfileAchievementDTO {
    private String id;
    private String title;
    private String category; // e.g. Academic, Hackathon, Competition, Award, Extracurricular, Volunteering
    private String organization;
    private String date;
    private String description;

    public ProfileAchievementDTO() {}

    public ProfileAchievementDTO(String id, String title, String category, String organization, String date, String description) {
        this.id = id;
        this.title = title;
        this.category = category;
        this.organization = organization;
        this.date = date;
        this.description = description;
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

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getOrganization() {
        return organization;
    }

    public void setOrganization(String organization) {
        this.organization = organization;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
