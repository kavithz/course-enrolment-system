package com.kavithpalansuriya.course_enrolment_system.controller.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

// This Java record stores calculation input. Jakarta validation checks the values before use
public record AssessmentCalculationRequest(
        @NotNull AssessmentType assessmentType,
        @NotNull @Positive Integer maximumMarks,
        @NotNull @DecimalMin("0.0") @DecimalMax("100.0") Double weightPercentage,
        @NotNull @DecimalMin("0.0") Double achievedMark) {

    // Lists the assessment types supported by the endpoint
    public enum AssessmentType {
        EXAM,
        COURSEWORK,
        PRESENTATION
    }
}
