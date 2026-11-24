package com.kavithpalansuriya.course_enrolment_system.model;

import java.time.LocalDate;

// Represents a presentation assessment
public class Presentation extends Assessment {
    private LocalDate presentationDate;
    private int durationMinutes;

    // Creates a presentation with its common and presentation-specific details
    public Presentation(Long assessmentId, String title, int maximumMarks, double weightPercentage,
            LocalDate presentationDate, int durationMinutes) {
        super(assessmentId, title, maximumMarks, weightPercentage);
        this.presentationDate = presentationDate;
        this.durationMinutes = durationMinutes;
    }

    @Override
    public String getAssessmentType() {
        return "Presentation";
    }

    @Override
    public double calculateWeightedMark(double achievedMark) {
        validateWeightedMarkInputs(achievedMark);
        return (achievedMark / getMaximumMarks()) * getWeightPercentage();
    }

    //Getters and Setters
    public LocalDate getPresentationDate() {
        return presentationDate;
    }

    public void setPresentationDate(LocalDate presentationDate) {
        this.presentationDate = presentationDate;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(int durationMinutes) {
        this.durationMinutes = durationMinutes;
    }
}
