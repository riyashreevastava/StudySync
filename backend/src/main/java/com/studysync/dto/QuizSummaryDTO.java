package com.studysync.dto;

public class QuizSummaryDTO {
    private Long id;
    private String title;
    private String description;
    private String subject;
    private String difficulty;
    private Integer durationMinutes;
    private Integer questionsCount;
    private Boolean active;
    private Integer bestScore; // Student's best score if any

    public QuizSummaryDTO() {}

    public QuizSummaryDTO(Long id, String title, String description, String subject, String difficulty, Integer durationMinutes, Integer questionsCount, Boolean active) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.subject = subject;
        this.difficulty = difficulty;
        this.durationMinutes = durationMinutes;
        this.questionsCount = questionsCount;
        this.active = active;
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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }

    public Integer getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(Integer durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    public Integer getQuestionsCount() {
        return questionsCount;
    }

    public Integer getTotalQuestions() {
        return questionsCount;
    }

    public void setQuestionsCount(Integer questionsCount) {
        this.questionsCount = questionsCount;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }

    public Integer getBestScore() {
        return bestScore;
    }

    public void setBestScore(Integer bestScore) {
        this.bestScore = bestScore;
    }
}
