package com.klu.evaluation.controller;

import com.klu.evaluation.dto.EvaluationRequest;
import com.klu.evaluation.dto.QuestionDTO;
import com.klu.evaluation.entity.Evaluation;
import com.klu.evaluation.repository.EvaluationRepository;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/evaluations")
public class EvaluationController {

    private final EvaluationRepository evaluationRepository;
    private final RestTemplate restTemplate;

    public EvaluationController(EvaluationRepository evaluationRepository, RestTemplate restTemplate) {
        this.evaluationRepository = evaluationRepository;
        this.restTemplate = restTemplate;
    }

    @PostMapping("/evaluate")
    public Evaluation evaluateSubmission(@RequestBody EvaluationRequest request) {
        // 1. Fetch questions with correct answers from ExamService via Eureka
        String url = "http://ExamService/exams/" + request.getExamId() + "/questions";
        QuestionDTO[] questions = restTemplate.getForObject(url, QuestionDTO[].class);

        double score = 0;
        double totalPossibleMarks = 0;
        Map<Long, String> submittedAnswers = request.getAnswers();

        // 2. Compare student answers with correct options
        if (questions != null) {
            for (QuestionDTO q : questions) {
                totalPossibleMarks += q.getMarks();
                if (submittedAnswers != null && submittedAnswers.containsKey(q.getQuestionId())) {
                    String studentAns = submittedAnswers.get(q.getQuestionId());
                    if (studentAns != null && studentAns.trim().equalsIgnoreCase(q.getCorrectOption().trim())) {
                        score += q.getMarks();
                    }
                }
            }
        }

        // 3. Calculate PASS / FAIL (40% passing criteria)
        double passThreshold = totalPossibleMarks * 0.4;
        String resultStatus = (score >= passThreshold) ? "PASS" : "FAIL";

        // 4. Save and return Evaluation
        Evaluation evaluation = new Evaluation(request.getSubmissionId(), score, resultStatus);
        return evaluationRepository.save(evaluation);
    }

    @GetMapping("/submission/{submissionId}")
    public Evaluation getEvaluationBySubmissionId(@PathVariable Long submissionId) {
        return evaluationRepository.findBySubmissionId(submissionId)
                .orElseThrow(() -> new RuntimeException("Evaluation not found for submissionId: " + submissionId));
    }

    @PostMapping
    public Evaluation createEvaluation(@RequestBody Evaluation evaluation) {
        return evaluationRepository.save(evaluation);
    }

    @GetMapping
    public List<Evaluation> getAllEvaluations() {
        return evaluationRepository.findAll();
    }

    @GetMapping("/{id}")
    public Evaluation getEvaluationById(@PathVariable Long id) {
        return evaluationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Evaluation not found"));
    }

    @DeleteMapping("/{id}")
    public String deleteEvaluation(@PathVariable Long id) {
        evaluationRepository.deleteById(id);
        return "Evaluation deleted successfully";
    }
}