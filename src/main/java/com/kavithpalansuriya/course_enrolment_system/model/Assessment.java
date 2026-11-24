package com.kavithpalansuriya.course_enrolment_system.model;

// Stores information shared by different kinds of assessments
public abstract class Assessment {
    private Long assessmentId;
    private String title;
    private int maximumMarks;
    private double weightPercentage;

    // Creates an assessment with its common details
    public Assessment(Long assessmentId, String title, int maximumMarks, double weightPercentage) {
        this.assessmentId = assessmentId;
        this.title = title;
        this.maximumMarks = maximumMarks;
        this.weightPercentage = weightPercentage;
    }

    // Each assessment type supplies its own type name
    public abstract String getAssessmentType();

    public abstract double calculateWeightedMark(double achievedMark);

    // Checks assessment settings and the student's mark before calculating.
    protected final void validateWeightedMarkInputs(double achievedMark) {
        int maximumMarks = getMaximumMarks();
        double weightPercentage = getWeightPercentage();

        if (maximumMarks <= 0) {
            throw new IllegalArgumentException("Maximum marks must be greater than zero.");
        }
        if (!(achievedMark >= 0 && achievedMark <= maximumMarks)) {
            throw new IllegalArgumentException("Achieved mark must be between zero and maximum marks.");
        }
        if (!(weightPercentage >= 0 && weightPercentage <= 100)) {
            throw new IllegalArgumentException("Weight percentage must be between 0 and 100.");
        }
    }

    //Getters and Setters
    public Long getAssessmentId() {
        return assessmentId;
    }

    public void setAssessmentId(Long assessmentId) {
        this.assessmentId = assessmentId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public int getMaximumMarks() {
        return maximumMarks;
    }

    public void setMaximumMarks(int maximumMarks) {
        this.maximumMarks = maximumMarks;
    }

    public double getWeightPercentage() {
        return weightPercentage;
    }

    public void setWeightPercentage(double weightPercentage) {
        this.weightPercentage = weightPercentage;
    }
}
