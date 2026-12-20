package com.studysync.dto;

public class QuizStatsDTO {
    private Integer totalAttempts = 0;
    private Integer averageScore = 0;
    private String bestSubject = "None";
    private Integer totalTimeMinutes = 0;
    private Integer passedCount = 0;

    public QuizStatsDTO() {}

    public QuizStatsDTO(Integer totalAttempts, Integer averageScore, String bestSubject, Integer totalTimeMinutes, Integer passedCount) {
        this.totalAttempts = totalAttempts;
        this.averageScore = averageScore;
        this.bestSubject = bestSubject;
        this.totalTimeMinutes = totalTimeMinutes;
        this.passedCount = passedCount;
    }

    public Integer getTotalAttempts() {
        return totalAttempts;
    }

    public void setTotalAttempts(Integer totalAttempts) {
        this.totalAttempts = totalAttempts;
    }

    public Integer getAverageScore() {
        return averageScore;
    }

    public void setAverageScore(Integer averageScore) {
        this.averageScore = averageScore;
    }

    public String getBestSubject() {
        return bestSubject;
    }

    public void setBestSubject(String bestSubject) {
        this.bestSubject = bestSubject;
    }

    public Integer getTotalTimeMinutes() {
        return totalTimeMinutes;
    }

    public void setTotalTimeMinutes(Integer totalTimeMinutes) {
        this.totalTimeMinutes = totalTimeMinutes;
    }

    public Integer getPassedCount() {
        return passedCount;
    }

    public void setPassedCount(Integer passedCount) {
        this.passedCount = passedCount;
    }
}
