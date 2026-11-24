package com.kavithpalansuriya.course_enrolment_system.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

class AssessmentWeightedMarkTest {

    @Test
    void examCalculatesCorrectWeightedMark() {
        // The achieved mark is converted to the corresponding share of the exam weight
        Exam exam = new Exam(1L, "Final exam", 100, 40, LocalDate.of(2026, 6, 1), 120);

        assertEquals(30.0, exam.calculateWeightedMark(75), 0.0001);
    }

    @Test
    void courseworkCalculatesCorrectWeightedMark() {
        // A score of 36 out of 40 earns 90% of the coursework weight
        Coursework coursework = new Coursework(
                2L, "Project", 40, 25, LocalDate.of(2026, 5, 1), "PDF");

        assertEquals(22.5, coursework.calculateWeightedMark(36), 0.0001);
    }

    @Test
    void presentationCalculatesCorrectWeightedMark() {
        // A score of 18 out of 20 earns 90% of the presentation weight
        Presentation presentation = new Presentation(
                3L, "Presentation", 20, 15, LocalDate.of(2026, 4, 1), 10);

        assertEquals(13.5, presentation.calculateWeightedMark(18), 0.0001);
    }

    @Test
    void rejectsNegativeAchievedMark() {
        // Marks cannot be below zero
        Exam exam = new Exam(4L, "Exam", 100, 40, LocalDate.of(2026, 6, 1), 120);

        assertThrows(IllegalArgumentException.class, () -> exam.calculateWeightedMark(-1));
    }

    @Test
    void rejectsAchievedMarkAboveMaximum() {
        // A student's mark cannot exceed the assessment's maximum
        Exam exam = new Exam(5L, "Exam", 100, 40, LocalDate.of(2026, 6, 1), 120);

        assertThrows(IllegalArgumentException.class, () -> exam.calculateWeightedMark(101));
    }

    @Test
    void rejectsZeroMaximumMarks() {
        // A maximum of zero would make the weighted-mark calculation invalid
        Exam exam = new Exam(6L, "Exam", 0, 40, LocalDate.of(2026, 6, 1), 120);

        assertThrows(IllegalArgumentException.class, () -> exam.calculateWeightedMark(0));
    }

    @Test
    void rejectsNegativeMaximumMarks() {
        // The maximum mark must be positive
        Exam exam = new Exam(7L, "Exam", -1, 40, LocalDate.of(2026, 6, 1), 120);

        assertThrows(IllegalArgumentException.class, () -> exam.calculateWeightedMark(0));
    }

    @Test
    void rejectsWeightBelowZero() {
        // Assessment weight cannot be negative
        Exam exam = new Exam(8L, "Exam", 100, -0.1, LocalDate.of(2026, 6, 1), 120);

        assertThrows(IllegalArgumentException.class, () -> exam.calculateWeightedMark(50));
    }

    @Test
    void rejectsWeightAboveOneHundred() {
        // Assessment weight cannot exceed 100 percent
        Exam exam = new Exam(9L, "Exam", 100, 100.1, LocalDate.of(2026, 6, 1), 120);

        assertThrows(IllegalArgumentException.class, () -> exam.calculateWeightedMark(50));
    }
}
