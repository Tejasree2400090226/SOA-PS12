package com.klu.submission.dto;

import java.util.Map;

public class SubmissionRequest {

    private Long examId;
    private Long studentId;
    private Map<Long, String> answers; // Key: questionId, Value: selected option ("A", "B", "C", "D")

    public SubmissionRequest() {
    }

    public Long getExamId() {
        return examId;
    }

    public void setExamId(Long examId) {
        this.examId = examId;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public Map<Long, String> getAnswers() {
        return answers;
    }

    public void setAnswers(Map<Long, String> answers) {
        this.answers = answers;
    }
}