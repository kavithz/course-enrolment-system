package com.kavithpalansuriya.course_enrolment_system.service;

import org.springframework.stereotype.Service;

import com.kavithpalansuriya.course_enrolment_system.model.Assessment;

// Spring-managed service for assessment calculations
@Service
public class AssessmentService {

    // Check the input then use polymorphism to calculate the mark for its assessment type
    public double calculateWeightedMark(Assessment assessment, double achievedMark) {
        if (assessment == null) {
            throw new IllegalArgumentException("Assessment must not be null.");
        }

        return assessment.calculateWeightedMark(achievedMark);
    }
}
