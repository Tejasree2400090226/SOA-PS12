package com.klu.submission.dto;

import java.util.Map;

public class EvaluationRequest {

    private Long submissionId;
    private Long examId;
    private Map<Long, String> answers;

    public EvaluationRequest() {
    }

    public EvaluationRequest(Long submissionId, Long examId, Map<Long, String> answers) {
        this.submissionId = submissionId;
        this.examId = examId;
        this.answers = answers;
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