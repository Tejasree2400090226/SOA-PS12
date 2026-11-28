package com.klu.evaluation.dto;

import java.util.Map;

public class EvaluationRequest {

    private Long submissionId;
    private Long examId;
    private Map<Long, String> answers; // Key: questionId, Value: selected option ("A", "B", "C", "D")

    public EvaluationRequest() {
    }

    public Long getSubmissionId() {
        return submissionId;
    }

    public void setSubmissionId(Long submissionId) {
        this.submissionId = submissionId;
    }

    public Long getExamId() {
        return examId;
    }

    public void setExamId(Long examId) {
        this.examId = examId;
    }

    public Map<Long, String> getAnswers() {
        return answers;
    }

    public void setAnswers(Map<Long, String> answers) {
        this.answers = answers;
    }
}