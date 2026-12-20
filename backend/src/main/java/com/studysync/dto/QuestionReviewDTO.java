package com.studysync.dto;

import java.util.ArrayList;
import java.util.List;

public class QuestionReviewDTO {
    private Long questionId;
    private String questionText;
    private Integer questionOrder;
    private String explanation;
    private Long selectedOptionId;
    private Long correctOptionId;
    private Boolean isCorrect;
    private Boolean isMarkedForReview;
    private List<OptionReviewDTO> options = new ArrayList<>();

    public QuestionReviewDTO() {}

    public static class OptionReviewDTO {
        private Long id;
        private String optionText;
        private Integer optionOrder;
        private Boolean isCorrect;

        public OptionReviewDTO() {}

        public OptionReviewDTO(Long id, String optionText, Integer optionOrder, Boolean isCorrect) {
            this.id = id;
            this.optionText = optionText;
            this.optionOrder = optionOrder;
            this.isCorrect = isCorrect;
        }

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getOptionText() {
            return optionText;
        }

        public void setOptionText(String optionText) {
            this.optionText = optionText;
        }

        public Integer getOptionOrder() {
            return optionOrder;
        }

        public void setOptionOrder(Integer optionOrder) {
            this.optionOrder = optionOrder;
        }

        public Boolean getIsCorrect() {
            return isCorrect;
        }

        public void setIsCorrect(Boolean isCorrect) {
            this.isCorrect = isCorrect;
        }
    }

    public Long getQuestionId() {
        return questionId;
    }

    public void setQuestionId(Long questionId) {
        this.questionId = questionId;
    }

    public String getQuestionText() {
        return questionText;
    }

    public void setQuestionText(String questionText) {
        this.questionText = questionText;
    }

    public Integer getQuestionOrder() {
        return questionOrder;
    }

    public void setQuestionOrder(Integer questionOrder) {
        this.questionOrder = questionOrder;
    }

    public String getExplanation() {
        return explanation;
    }

    public void setExplanation(String explanation) {
        this.explanation = explanation;
    }

    public Long getSelectedOptionId() {
        return selectedOptionId;
    }

    public void setSelectedOptionId(Long selectedOptionId) {
        this.selectedOptionId = selectedOptionId;
    }

    public Long getCorrectOptionId() {
        return correctOptionId;
    }

    public void setCorrectOptionId(Long correctOptionId) {
        this.correctOptionId = correctOptionId;
    }

    public Boolean getIsCorrect() {
        return isCorrect;
    }

    public void setIsCorrect(Boolean isCorrect) {
        this.isCorrect = isCorrect;
    }

    public Boolean getIsMarkedForReview() {
        return isMarkedForReview;
    }

    public void setIsMarkedForReview(Boolean isMarkedForReview) {
        this.isMarkedForReview = isMarkedForReview;
    }

    public List<OptionReviewDTO> getOptions() {
        return options;
    }

    public void setOptions(List<OptionReviewDTO> options) {
        this.options = options;
    }
}
