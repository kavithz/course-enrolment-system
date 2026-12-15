package com.kavithpalansuriya.course_enrolment_system.controller;

import java.util.List;
import java.util.Map;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.kavithpalansuriya.course_enrolment_system.exception.BadRequestException;
import com.kavithpalansuriya.course_enrolment_system.exception.NotFoundException;
import com.kavithpalansuriya.course_enrolment_system.model.Lecturer;
import com.kavithpalansuriya.course_enrolment_system.service.LecturerService;

import io.swagger.v3.oas.annotations.Operation;

// Provides lecturer web endpoints and sends work to LecturerService
@RestController
@RequestMapping("/lecturers")
public class LecturerController {
    private final LecturerService lecturerService;

    // Spring supplies the service through the constructor
    public LecturerController(LecturerService lecturerService) {
        this.lecturerService = lecturerService;
    }

    // Check the request then create the lecturer and return it
    @Operation(summary = "Create a lecturer")
    @PostMapping
    public ResponseEntity<?> createLecturer(@Valid @RequestBody Lecturer lecturer) {
        if (lecturer == null || lecturer.getLecturerId() == null) {
            throw new BadRequestException("A lecturer ID is required.");
        }

        Lecturer savedLecturer = lecturerService.createLecturer(lecturer);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedLecturer);
    }

    // These endpoints list and search lecturers or return one lecturer or a count
    @Operation(summary = "Get all lecturers")
    @GetMapping
    public ResponseEntity<List<Lecturer>> getAllLecturers() {
        return ResponseEntity.ok(lecturerService.getAllLecturers());
    }

    @Operation(summary = "Search lecturers by name or department")
    @GetMapping("/search")
    public ResponseEntity<?> searchLecturers(@RequestParam(required = false) String name) {
        if (name == null || name.isBlank()) {
            throw new BadRequestException("Search name must not be blank.");
        }

        return ResponseEntity.ok(lecturerService.searchLecturersByName(name));
    }

    @Operation(summary = "Get the total number of lecturers")
    @GetMapping("/summary")
    public ResponseEntity<Map<String, Long>> getLecturerSummary() {
        return ResponseEntity.ok(Map.of("totalLecturers", lecturerService.getTotalLecturerCount()));
    }

    // Optional holds the lecturer when found and the endpoint reports an error if it is missing
    @Operation(summary = "Get a lecturer by ID")
    @GetMapping("/{id}")
    public ResponseEntity<?> getLecturerById(@PathVariable Long id) {
        Lecturer lecturer = lecturerService.findLecturerById(id)
                .orElseThrow(() -> new NotFoundException("Lecturer with ID " + id + " was not found."));
        return ResponseEntity.ok(lecturer);
    }

    // These endpoints update a lecturer or delete it
    @Operation(summary = "Update an existing lecturer")
    @PutMapping("/{id}")
    public ResponseEntity<?> updateLecturer(@PathVariable Long id, @Valid @RequestBody Lecturer lecturer) {
        if (lecturer == null) {
            throw new BadRequestException("A lecturer request body is required.");
        }

        Lecturer updatedLecturer = lecturerService.updateLecturer(id, lecturer);
        return ResponseEntity.ok(updatedLecturer);
    }

    @Operation(summary = "Delete a lecturer by ID")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteLecturer(@PathVariable Long id) {
        lecturerService.deleteLecturerById(id);
        return ResponseEntity.noContent().build();
    }
}
