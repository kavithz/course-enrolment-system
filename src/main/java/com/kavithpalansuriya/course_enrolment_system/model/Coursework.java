package com.kavithpalansuriya.course_enrolment_system.model;

import java.time.LocalDate;

// Coursework extends Assessment. It adds a due date and submission format
public class Coursework extends Assessment {
    private LocalDate dueDate;
    private String submissionFormat;

    // Create coursework with shared details and coursework details
    public Coursework(Long assessmentId, String title, int maximumMarks, double weightPercentage,
            LocalDate dueDate, String submissionFormat) {
        super(assessmentId, title, maximumMarks, weightPercentage);
        this.dueDate = dueDate;
        this.submissionFormat = submissionFormat;
    }

    // These methods give coursework its name and weighted mark calculation
    @Override
    public String getAssessmentType() {
        return "Coursework";
    }

    @Override
    public double calculateWeightedMark(double achievedMark) {
        validateWeightedMarkInputs(achievedMark);
        return (achievedMark / getMaximumMarks()) * getWeightPercentage();
    }

    // Getters and setters provide access to coursework details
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
