package com.kavithpalansuriya.course_enrolment_system.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import com.kavithpalansuriya.course_enrolment_system.model.Assessment;
import com.kavithpalansuriya.course_enrolment_system.model.Coursework;
import com.kavithpalansuriya.course_enrolment_system.model.Exam;
import com.kavithpalansuriya.course_enrolment_system.model.Presentation;

class AssessmentServiceTest {

    private final AssessmentService assessmentService = new AssessmentService();

    @Test
    void calculatesExamWeightedMarkThroughAssessmentType() {
        Assessment assessment = new Exam(
                1L, "Final exam", 100, 40, LocalDate.of(2026, 6, 1), 120);

        assertEquals(30.0, assessmentService.calculateWeightedMark(assessment, 75), 0.0001);
    }

    @Test
    void calculatesCourseworkWeightedMarkThroughAssessmentType() {
        Assessment assessment = new Coursework(
                2L, "Project", 40, 25, LocalDate.of(2026, 5, 1), "PDF");

        assertEquals(22.5, assessmentService.calculateWeightedMark(assessment, 36), 0.0001);
    }

    @Test
    void calculatesPresentationWeightedMarkThroughAssessmentType() {
        Assessment assessment = new Presentation(
                3L, "Presentation", 20, 15, LocalDate.of(2026, 4, 1), 10);

        assertEquals(13.5, assessmentService.calculateWeightedMark(assessment, 18), 0.0001);
    }

    @Test
    void rejectsNullAssessment() {
        assertThrows(
                IllegalArgumentException.class,
                () -> assessmentService.calculateWeightedMark(null, 50));
    }

    @Test
    void delegatesInvalidMarkValidationToAssessment() {
        Assessment assessment = new Exam(
                4L, "Final exam", 100, 40, LocalDate.of(2026, 6, 1), 120);

        assertThrows(
                IllegalArgumentException.class,
                () -> assessmentService.calculateWeightedMark(assessment, 101));
    }
}
