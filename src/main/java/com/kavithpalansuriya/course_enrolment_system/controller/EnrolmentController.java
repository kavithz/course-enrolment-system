package com.kavithpalansuriya.course_enrolment_system.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.kavithpalansuriya.course_enrolment_system.exception.NotFoundException;
import com.kavithpalansuriya.course_enrolment_system.model.Enrolment;
import com.kavithpalansuriya.course_enrolment_system.service.EnrolmentService;

import io.swagger.v3.oas.annotations.Operation;

// Provides web endpoints for enrolment operations
@RestController
@RequestMapping("/enrolments")
public class EnrolmentController {
    private final EnrolmentService enrolmentService;

    // Spring supplies the service through the constructor
    public EnrolmentController(EnrolmentService enrolmentService) {
        this.enrolmentService = enrolmentService;
    }

    // Create an enrolment and return the new record
    @Operation(summary = "Enrol a student on a module")
    @PostMapping("/students/{studentId}/modules/{moduleId}")
    public ResponseEntity<?> enrolStudent(
            @PathVariable Long studentId,
            @PathVariable Long moduleId) {
        Enrolment enrolment = enrolmentService.enrolStudent(studentId, moduleId);
        return ResponseEntity.status(HttpStatus.CREATED).body(enrolment);
    }

    // These endpoints return all enrolments or one enrolment
    @Operation(summary = "Get all enrolments")
    @GetMapping
    public ResponseEntity<List<Enrolment>> getAllEnrolments() {
        return ResponseEntity.ok(enrolmentService.getAllEnrolments());
    }

    // Optional holds the enrolment when found and the endpoint reports an error if it is missing
    @Operation(summary = "Get an enrolment by ID")
    @GetMapping("/{id}")
    public ResponseEntity<?> getEnrolmentById(@PathVariable Long id) {
        return enrolmentService.findEnrolmentById(id)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseThrow(() -> new NotFoundException("Enrolment with ID " + id + " was not found."));
    }

    // Delete an enrolment
    @Operation(summary = "Delete an enrolment by ID")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEnrolment(@PathVariable Long id) {
        enrolmentService.deleteEnrolmentById(id);
        return ResponseEntity.noContent().build();
    }
}
