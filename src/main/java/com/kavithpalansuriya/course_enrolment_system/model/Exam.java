package com.kavithpalansuriya.course_enrolment_system.model;

import java.time.LocalDate;

// Exam extends Assessment. It adds an exam date and duration
public class Exam extends Assessment {
    private LocalDate examDate;
    private int durationMinutes;

    // Create an exam with shared details and exam details
    public Exam(Long assessmentId, String title, int maximumMarks, double weightPercentage,
            LocalDate examDate, int durationMinutes) {
        super(assessmentId, title, maximumMarks, weightPercentage);
        this.examDate = examDate;
        this.durationMinutes = durationMinutes;
    }

    // These methods give exams their name and weighted mark calculation
    @Override
    public String getAssessmentType() {
        return "Exam";
    }

    @Override
    public double calculateWeightedMark(double achievedMark) {
        validateWeightedMarkInputs(achievedMark);
        return (achievedMark / getMaximumMarks()) * getWeightPercentage();
    }

    // Getters and setters provide access to exam details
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
