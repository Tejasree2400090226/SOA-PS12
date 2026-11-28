package com.klu.submission.controller;

import com.klu.submission.dto.EvaluationResponse;
import com.klu.submission.dto.SubmissionRequest;
import com.klu.submission.entity.Submission;
import com.klu.submission.repository.SubmissionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SubmissionControllerTest {

    @Mock
    private SubmissionRepository submissionRepository;

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private SubmissionController submissionController;

    @Test
    void testCreateSubmission_Success() throws Exception {
        Submission saved = new Submission(1L, 101L, "{\"1\":\"B\"}");
        saved.setSubmissionId(50L);
        when(submissionRepository.save(any(Submission.class))).thenReturn(saved);

        EvaluationResponse evalResponse = new EvaluationResponse();
        evalResponse.setEvaluationId(10L);
        evalResponse.setSubmissionId(50L);
        evalResponse.setScore(10.0);
        evalResponse.setResultStatus("PASS");

        when(restTemplate.postForObject(
                eq("http://EvaluationService/evaluations/evaluate"),
                any(),
                eq(EvaluationResponse.class)
        )).thenReturn(evalResponse);

        SubmissionRequest request = new SubmissionRequest();
        request.setExamId(1L);
        request.setStudentId(101L);
        request.setAnswers(Map.of(1L, "B"));

        ResponseEntity<?> response = submissionController.createSubmission(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        Map<?, ?> body = (Map<?, ?>) response.getBody();
        assertNotNull(body);
        assertEquals("SUBMITTED_AND_EVALUATED", body.get("status"));
        verify(submissionRepository, times(1)).save(any(Submission.class));
    }

    @Test
    void testCreateSubmission_MissingAnswers_ReturnsBadRequest() throws Exception {
        SubmissionRequest invalidRequest = new SubmissionRequest();
        invalidRequest.setExamId(1L);
        invalidRequest.setStudentId(101L);

        ResponseEntity<?> response = submissionController.createSubmission(invalidRequest);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        verify(submissionRepository, never()).save(any());
    }
}