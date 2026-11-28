package com.klu.exam.controller;

import com.klu.exam.entity.Exam;
import com.klu.exam.repository.ExamRepository;
import com.klu.exam.repository.QuestionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ExamControllerTest {

    @Mock
    private ExamRepository examRepository;

    @Mock
    private QuestionRepository questionRepository;

    @InjectMocks
    private ExamController examController;

    @Test
    void testCreateAndGetExams() {
        Exam exam = new Exam();
        exam.setTitle("SOA Quiz");
        exam.setDuration(30);
        exam.setTotalMarks(20);

        when(examRepository.save(any(Exam.class))).thenReturn(exam);
        when(examRepository.findAll()).thenReturn(List.of(exam));

        Exam saved = examController.createExam(exam);
        assertEquals("SOA Quiz", saved.getTitle());

        List<Exam> exams = examController.getAllExams();
        assertEquals(1, exams.size());
        verify(examRepository, times(1)).save(any(Exam.class));
    }

    @Test
    void testGetExamById() {
        Exam exam = new Exam();
        exam.setExamId(1L);
        exam.setTitle("Java Microservices");

        when(examRepository.findById(1L)).thenReturn(Optional.of(exam));

        Exam found = examController.getExamById(1L);
        assertNotNull(found);
        assertEquals("Java Microservices", found.getTitle());
    }
}