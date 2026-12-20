package com.studysync.dto;

import java.util.HashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public class SubmitQuizRequestDTO {

    // Map of questionId -> selectedOptionId
    private Map<Long, Long> answers = new HashMap<>();

    // List of questionIds flagged for review
    private List<Long> markedForReview = new ArrayList<>();

    @Min(0) @Max(43200)
    private Integer timeSpentSeconds = 0;

    public SubmitQuizRequestDTO() {}

    public Map<Long, Long> getAnswers() {
        return answers;
    }

    public void setAnswers(Map<Long, Long> answers) {
        this.answers = answers;
    }

    public List<Long> getMarkedForReview() {
        return markedForReview;
    }

    public void setMarkedForReview(List<Long> markedForReview) {
        this.markedForReview = markedForReview;
    }

    public Integer getTimeSpentSeconds() {
        return timeSpentSeconds;
    }

    public void setTimeSpentSeconds(Integer timeSpentSeconds) {
        this.timeSpentSeconds = timeSpentSeconds;
    }
}
