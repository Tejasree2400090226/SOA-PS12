package com.klu.submission.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.klu.submission.dto.EvaluationRequest;
import com.klu.submission.dto.EvaluationResponse;
import com.klu.submission.dto.SubmissionRequest;
import com.klu.submission.entity.Submission;
import com.klu.submission.repository.SubmissionRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/submissions")
public class SubmissionController {

    private final SubmissionRepository submissionRepository;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public SubmissionController(SubmissionRepository submissionRepository, RestTemplate restTemplate) {
        this.submissionRepository = submissionRepository;
        this.restTemplate = restTemplate;
    }

    @PostMapping
    public ResponseEntity<?> createSubmission(@RequestBody SubmissionRequest request) throws JsonProcessingException {
        // 1. Validate submission
        if (request.getExamId() == null || request.getStudentId() == null || request.getAnswers() == null || request.getAnswers().isEmpty()) {
            return ResponseEntity.badRequest().body("examId, studentId, and answers are required");
        }

        // 2. Save submission in submissiondb
        String answersJson = objectMapper.writeValueAsString(request.getAnswers());
        Submission submission = new Submission(request.getExamId(), request.getStudentId(), answersJson);
        Submission savedSubmission = submissionRepository.save(submission);

        // 3. Automatically call EvaluationService via Eureka
        EvaluationRequest evalRequest = new EvaluationRequest(
                savedSubmission.getSubmissionId(),
                savedSubmission.getExamId(),
                request.getAnswers()
        );
        EvaluationResponse evaluation = restTemplate.postForObject(
                "http://EvaluationService/evaluations/evaluate",
                evalRequest,
                EvaluationResponse.class
        );

        // 4. Return submission confirmation + evaluation result
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("status", "SUBMITTED_AND_EVALUATED");
        response.put("submission", savedSubmission);
        response.put("evaluation", evaluation);

        return ResponseEntity.ok(response);
    }

    @GetMapping
    public List<Submission> getAllSubmissions() {
        return submissionRepository.findAll();
    }

    @GetMapping("/{id}")
    public Submission getSubmissionById(@PathVariable Long id) {
        return submissionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Submission not found"));
    }

    @DeleteMapping("/{id}")
    public String deleteSubmission(@PathVariable Long id) {
        submissionRepository.deleteById(id);
        return "Submission deleted successfully";
    }
}