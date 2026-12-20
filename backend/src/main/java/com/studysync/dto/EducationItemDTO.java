package com.studysync.dto;

public class EducationItemDTO {
    private String id;
    private String degree;
    private String institution;
    private String branch;
    private String currentYearSemester;
    private String location;
    private String startDate;
    private String endDate;
    private String gpa;
    private String highlights;

    public EducationItemDTO() {}

    public EducationItemDTO(String id, String degree, String institution, String location, String startDate, String endDate, String gpa, String highlights) {
        this.id = id;
        this.degree = degree;
        this.institution = institution;
        this.location = location;
        this.startDate = startDate;
        this.endDate = endDate;
        this.gpa = gpa;
        this.highlights = highlights;
    }

    public EducationItemDTO(String id, String degree, String institution, String branch, String currentYearSemester, String location, String startDate, String endDate, String gpa, String highlights) {
        this.id = id;
        this.degree = degree;
        this.institution = institution;
        this.branch = branch;
        this.currentYearSemester = currentYearSemester;
        this.location = location;
        this.startDate = startDate;
        this.endDate = endDate;
        this.gpa = gpa;
        this.highlights = highlights;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getDegree() {
        return degree;
    }

    public void setDegree(String degree) {
        this.degree = degree;
    }

    public String getInstitution() {
        return institution;
    }

    public void setInstitution(String institution) {
        this.institution = institution;
    }

    public String getBranch() {
        return branch;
    }

    public void setBranch(String branch) {
        this.branch = branch;
    }

    public String getCurrentYearSemester() {
        return currentYearSemester;
    }

    public void setCurrentYearSemester(String currentYearSemester) {
        this.currentYearSemester = currentYearSemester;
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

    public String getGpa() {
        return gpa;
    }

    public void setGpa(String gpa) {
        this.gpa = gpa;
    }

    public String getHighlights() {
        return highlights;
    }

    public void setHighlights(String highlights) {
        this.highlights = highlights;
    }
}
