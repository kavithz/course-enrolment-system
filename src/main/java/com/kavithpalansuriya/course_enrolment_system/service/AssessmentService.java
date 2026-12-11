package com.kavithpalansuriya.course_enrolment_system.service;

import org.springframework.stereotype.Service;

import com.kavithpalansuriya.course_enrolment_system.model.Assessment;

@Service
public class AssessmentService {

    public double calculateWeightedMark(Assessment assessment, double achievedMark) {
        if (assessment == null) {
            throw new IllegalArgumentException("Assessment must not be null.");
        }

        return assessment.calculateWeightedMark(achievedMark);
    }
}
