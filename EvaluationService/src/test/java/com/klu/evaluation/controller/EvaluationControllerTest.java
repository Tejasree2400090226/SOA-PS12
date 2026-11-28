package com.klu.evaluation.controller;

import com.klu.evaluation.dto.EvaluationRequest;
import com.klu.evaluation.dto.QuestionDTO;
import com.klu.evaluation.entity.Evaluation;
import com.klu.evaluation.repository.EvaluationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EvaluationControllerTest {

    @Mock
    private EvaluationRepository evaluationRepository;

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private EvaluationController evaluationController;

    @Test
    void testEvaluateSubmission_Pass() {
        QuestionDTO q1 = new QuestionDTO();
        q1.setQuestionId(1L);
        q1.setCorrectOption("B");
        q1.setMarks(10);

        QuestionDTO q2 = new QuestionDTO();
        q2.setQuestionId(2L);
        q2.setCorrectOption("A");
        q2.setMarks(10);

        when(restTemplate.getForObject(eq("http://ExamService/exams/1/questions"), eq(QuestionDTO[].class)))
                .thenReturn(new QuestionDTO[]{q1, q2});

        when(evaluationRepository.save(any(Evaluation.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        EvaluationRequest request = new EvaluationRequest();
        request.setSubmissionId(100L);
        request.setExamId(1L);
        request.setAnswers(Map.of(1L, "B", 2L, "A"));

        Evaluation result = evaluationController.evaluateSubmission(request);

        assertNotNull(result);
        assertEquals(20.0, result.getScore());
        assertEquals("PASS", result.getResultStatus());
        verify(evaluationRepository, times(1)).save(any(Evaluation.class));
    }

    @Test
    void testEvaluateSubmission_Fail() {
        QuestionDTO q1 = new QuestionDTO();
        q1.setQuestionId(1L);
        q1.setCorrectOption("B");
        q1.setMarks(10);

        when(restTemplate.getForObject(eq("http://ExamService/exams/1/questions"), eq(QuestionDTO[].class)))
                .thenReturn(new QuestionDTO[]{q1});

        when(evaluationRepository.save(any(Evaluation.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        EvaluationRequest request = new EvaluationRequest();
        request.setSubmissionId(101L);
        request.setExamId(1L);
        request.setAnswers(Map.of(1L, "C"));

        Evaluation result = evaluationController.evaluateSubmission(request);

        assertEquals(0.0, result.getScore());
        assertEquals("FAIL", result.getResultStatus());
    }
}