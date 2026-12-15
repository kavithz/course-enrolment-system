package com.kavithpalansuriya.course_enrolment_system.controller;

import java.util.Map;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.kavithpalansuriya.course_enrolment_system.controller.dto.AssessmentCalculationRequest;
import com.kavithpalansuriya.course_enrolment_system.exception.BadRequestException;
import com.kavithpalansuriya.course_enrolment_system.model.Assessment;
import com.kavithpalansuriya.course_enrolment_system.model.Coursework;
import com.kavithpalansuriya.course_enrolment_system.model.Exam;
import com.kavithpalansuriya.course_enrolment_system.model.Presentation;
import com.kavithpalansuriya.course_enrolment_system.service.AssessmentService;

import io.swagger.v3.oas.annotations.Operation;

// Provides the assessment calculation endpoint and sends calculations to the service
@RestController
@RequestMapping("/assessments")
public class AssessmentController {
    private final AssessmentService assessmentService;

    // Spring supplies the service through the constructor
    public AssessmentController(AssessmentService assessmentService) {
        this.assessmentService = assessmentService;
    }

    // Build an assessment from the request then calculate and return its weighted mark
    @Operation(summary = "Calculate a weighted assessment mark")
    @PostMapping("/calculate")
    public ResponseEntity<Map<String, Object>> calculateWeightedMark(
            @Valid @RequestBody AssessmentCalculationRequest request) {
        Assessment assessment = createAssessment(request);
        double weightedMark;
        try {
            weightedMark = assessmentService.calculateWeightedMark(assessment, request.achievedMark());
        } catch (IllegalArgumentException exception) {
            // Return invalid marks as a request error
            throw new BadRequestException(exception.getMessage());
        }

        return ResponseEntity.ok(Map.of(
                "assessmentType", assessment.getAssessmentType(),
                "weightedMark", weightedMark));
    }

    // Create the matching assessment type. Each type calculates its own weighted mark
    private Assessment createAssessment(AssessmentCalculationRequest request) {
        int maximumMarks = request.maximumMarks();
        double weightPercentage = request.weightPercentage();
        return switch (request.assessmentType()) {
            case EXAM -> new Exam(null, null, maximumMarks, weightPercentage, null, 0);
            case COURSEWORK -> new Coursework(null, null, maximumMarks, weightPercentage, null, null);
            case PRESENTATION -> new Presentation(null, null, maximumMarks, weightPercentage, null, 0);
        };
    }
}
