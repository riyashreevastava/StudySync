package com.studysync.dto;

import jakarta.validation.constraints.NotNull;

public class SaveAnswerRequestDTO {

    @NotNull
    private Long questionId;

    private Long selectedOptionId;

    private Boolean markedForReview = false;

    public SaveAnswerRequestDTO() {}

    public Long getQuestionId() {
        return questionId;
    }

    public void setQuestionId(Long questionId) {
        this.questionId = questionId;
    }

    public Long getSelectedOptionId() {
        return selectedOptionId;
    }

    public void setSelectedOptionId(Long selectedOptionId) {
        this.selectedOptionId = selectedOptionId;
    }

    public Boolean getMarkedForReview() {
        return markedForReview;
    }

    public void setMarkedForReview(Boolean markedForReview) {
        this.markedForReview = markedForReview;
    }
}
