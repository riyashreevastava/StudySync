package com.studysync.dto;

import java.util.ArrayList;
import java.util.List;

public class QuestionDTO {
    private Long id;
    private String questionText;
    private Integer questionOrder;
    private List<OptionDTO> options = new ArrayList<>();

    public QuestionDTO() {}

    public QuestionDTO(Long id, String questionText, Integer questionOrder, List<OptionDTO> options) {
        this.id = id;
        this.questionText = questionText;
        this.questionOrder = questionOrder;
        this.options = options;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public List<OptionDTO> getOptions() {
        return options;
    }

    public void setOptions(List<OptionDTO> options) {
        this.options = options;
    }
}
