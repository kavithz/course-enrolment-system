package com.kavithpalansuriya.course_enrolment_system.model;

import java.time.LocalDate;

// Presentation extends Assessment. It adds a presentation date and duration
public class Presentation extends Assessment {
    private LocalDate presentationDate;
    private int durationMinutes;

    // Create a presentation with shared details and presentation details
    public Presentation(Long assessmentId, String title, int maximumMarks, double weightPercentage,
            LocalDate presentationDate, int durationMinutes) {
        super(assessmentId, title, maximumMarks, weightPercentage);
        this.presentationDate = presentationDate;
        this.durationMinutes = durationMinutes;
    }

    // These methods give presentations their name and weighted mark calculation
    @Override
    public String getAssessmentType() {
        return "Presentation";
    }

    @Override
    public double calculateWeightedMark(double achievedMark) {
        validateWeightedMarkInputs(achievedMark);
        return (achievedMark / getMaximumMarks()) * getWeightPercentage();
    }

    // Getters and setters provide access to presentation details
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
