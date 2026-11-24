package com.kavithpalansuriya.course_enrolment_system.model;

import java.time.LocalDate;

// Represents a coursework assessment
public class Coursework extends Assessment {
    private LocalDate dueDate;
    private String submissionFormat;

    // Creates coursework with its common and coursework-specific details
    public Coursework(Long assessmentId, String title, int maximumMarks, double weightPercentage,
            LocalDate dueDate, String submissionFormat) {
        super(assessmentId, title, maximumMarks, weightPercentage);
        this.dueDate = dueDate;
        this.submissionFormat = submissionFormat;
    }

    @Override
    public String getAssessmentType() {
        return "Coursework";
    }

    @Override
    public double calculateWeightedMark(double achievedMark) {
        validateWeightedMarkInputs(achievedMark);
        return (achievedMark / getMaximumMarks()) * getWeightPercentage();
    }

    //Getters and Setters
    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public String getSubmissionFormat() {
        return submissionFormat;
    }

    public void setSubmissionFormat(String submissionFormat) {
        this.submissionFormat = submissionFormat;
    }
}
