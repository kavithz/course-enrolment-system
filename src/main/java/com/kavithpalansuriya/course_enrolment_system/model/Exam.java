package com.kavithpalansuriya.course_enrolment_system.model;

import java.time.LocalDate;

// Represents an exam assessment
public class Exam extends Assessment {
    private LocalDate examDate;
    private int durationMinutes;

    // Creates an exam with its common and exam-specific details
    public Exam(Long assessmentId, String title, int maximumMarks, double weightPercentage,
            LocalDate examDate, int durationMinutes) {
        super(assessmentId, title, maximumMarks, weightPercentage);
        this.examDate = examDate;
        this.durationMinutes = durationMinutes;
    }

    @Override
    public String getAssessmentType() {
        return "Exam";
    }

    @Override
    public double calculateWeightedMark(double achievedMark) {
        validateWeightedMarkInputs(achievedMark);
        return (achievedMark / getMaximumMarks()) * getWeightPercentage();
    }

    //Getters and Setters
    public LocalDate getExamDate() {
        return examDate;
    }

    public void setExamDate(LocalDate examDate) {
        this.examDate = examDate;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(int durationMinutes) {
        this.durationMinutes = durationMinutes;
    }
}
