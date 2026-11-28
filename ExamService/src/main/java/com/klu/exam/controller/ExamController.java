package com.klu.exam.controller;

import com.klu.exam.entity.Exam;
import com.klu.exam.entity.Question;
import com.klu.exam.repository.ExamRepository;
import com.klu.exam.repository.QuestionRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/exams")
public class ExamController {

    private final ExamRepository examRepository;
    private final QuestionRepository questionRepository;

    public ExamController(ExamRepository examRepository, QuestionRepository questionRepository) {
        this.examRepository = examRepository;
        this.questionRepository = questionRepository;
    }

    @PostMapping
    public Exam createExam(@RequestBody Exam exam) {
        if (exam.getQuestions() != null) {
            for (Question q : exam.getQuestions()) {
                q.setExam(exam);
            }
        }
        return examRepository.save(exam);
    }

    @GetMapping
    public List<Exam> getAllExams() {
        return examRepository.findAll();
    }

    @GetMapping("/{id}")
    public Exam getExamById(@PathVariable Long id) {
        return examRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Exam not found with id: " + id));
    }

    @DeleteMapping("/{id}")
    public String deleteExam(@PathVariable Long id) {
        examRepository.deleteById(id);
        return "Exam deleted successfully";
    }

    // Add a single question to an existing exam
    @PostMapping("/{examId}/questions")
    public Question addQuestionToExam(@PathVariable Long examId, @RequestBody Question question) {
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new RuntimeException("Exam not found with id: " + examId));
        question.setExam(exam);
        return questionRepository.save(question);
    }

    // Add multiple questions at once to an existing exam
    @PostMapping("/{examId}/questions/bulk")
    public List<Question> addQuestionsBulk(@PathVariable Long examId, @RequestBody List<Question> questions) {
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new RuntimeException("Exam not found with id: " + examId));
        for (Question q : questions) {
            q.setExam(exam);
        }
        return questionRepository.saveAll(questions);
    }

    // Get all questions for an exam (used by EvaluationService & Admin)
    @GetMapping("/{examId}/questions")
    public List<Question> getQuestionsByExamId(@PathVariable Long examId) {
        return questionRepository.findByExamExamId(examId);
    }
}