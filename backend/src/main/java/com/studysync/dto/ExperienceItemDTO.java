package com.studysync.dto;

import java.util.ArrayList;
import java.util.List;

public class ExperienceItemDTO {
    private String id;
    private String role;
    private String company;
    private String location;
    private String startDate;
    private String endDate;
    private Boolean current = false;
    private List<String> bullets = new ArrayList<>();
    private String keyContributions;

    public ExperienceItemDTO() {}

    public ExperienceItemDTO(String id, String role, String company, String location, String startDate, String endDate, Boolean current, List<String> bullets) {
        this.id = id;
        this.role = role;
        this.company = company;
        this.location = location;
        this.startDate = startDate;
        this.endDate = endDate;
        this.current = current != null ? current : false;
        this.bullets = bullets != null ? bullets : new ArrayList<>();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getCompany() {
        return company;
    }

    public void setCompany(String company) {
        this.company = company;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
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

    public Boolean getCurrent() {
        return current;
    }

    public void setCurrent(Boolean current) {
        this.current = current != null ? current : false;
    }

    public List<String> getBullets() {
        return bullets;
    }

    public void setBullets(List<String> bullets) {
        this.bullets = bullets != null ? bullets : new ArrayList<>();
    }

    public String getKeyContributions() {
        return keyContributions;
    }

    public void setKeyContributions(String keyContributions) {
        this.keyContributions = keyContributions;
    }
}
