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
import com.kavithpalansuriya.course_enrolment_system.model.Student;
import com.kavithpalansuriya.course_enrolment_system.service.EnrolmentService;
import com.kavithpalansuriya.course_enrolment_system.service.StudentService;

import io.swagger.v3.oas.annotations.Operation;

// Provides student web endpoints and student enrolment queries
@RestController
@RequestMapping("/students")
public class StudentController {
    private final StudentService studentService;
    private final EnrolmentService enrolmentService;

    // Spring supplies both services through the constructor
    public StudentController(StudentService studentService, EnrolmentService enrolmentService) {
        this.studentService = studentService;
        this.enrolmentService = enrolmentService;
    }

    // Check the request then create the student and return it
    @Operation(summary = "Create a student")
    @PostMapping
    public ResponseEntity<?> createStudent(@Valid @RequestBody Student student) {
        if (student == null || student.getStudentId() == null) {
            throw new BadRequestException("A student ID is required.");
        }

        Student savedStudent = studentService.createStudent(student);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedStudent);
    }

    // These endpoints list and search students or return one student or a count
    @Operation(summary = "Get all students")
    @GetMapping
    public ResponseEntity<List<Student>> getAllStudents() {
        return ResponseEntity.ok(studentService.getAllStudents());
    }

    @Operation(summary = "Search students by first or last name")
    @GetMapping("/search")
    public ResponseEntity<?> searchStudents(@RequestParam(required = false) String name) {
        if (name == null || name.isBlank()) {
            throw new BadRequestException("Search name must not be blank.");
        }

        return ResponseEntity.ok(studentService.searchStudentsByName(name));
    }

    @Operation(summary = "Get the total number of students")
    @GetMapping("/summary")
    public ResponseEntity<Map<String, Long>> getStudentSummary() {
        return ResponseEntity.ok(Map.of("totalStudents", studentService.getTotalStudentCount()));
    }

    // Optional holds the student when found and the endpoint reports an error if it is missing
    @Operation(summary = "Get a student by ID")
    @GetMapping("/{id}")
    public ResponseEntity<?> getStudentById(@PathVariable Long id) {
        Student student = studentService.findStudentById(id)
                .orElseThrow(() -> new NotFoundException("Student with ID " + id + " was not found."));
        return ResponseEntity.ok(student);
    }

    // These endpoints return the student's enrolments or enrolment history
    @Operation(summary = "Get enrolments for a student")
    @GetMapping("/{studentId}/enrolments")
    public ResponseEntity<?> getEnrolmentsByStudentId(@PathVariable Long studentId) {
        if (studentId == null) {
            throw new BadRequestException("A student ID is required.");
        }

        return ResponseEntity.ok(enrolmentService.getEnrolmentsByStudentId(studentId));
    }

    @Operation(summary = "Get enrolment history for a student")
    @GetMapping("/{studentId}/enrolment-history")
    public ResponseEntity<?> getEnrolmentHistoryByStudentId(@PathVariable Long studentId) {
        if (studentId == null) {
            throw new BadRequestException("A student ID is required.");
        }

        return ResponseEntity.ok(enrolmentService.getEnrolmentHistoryByStudentId(studentId));
    }

    // These endpoints update a student or delete it
    @Operation(summary = "Update an existing student")
    @PutMapping("/{id}")
    public ResponseEntity<?> updateStudent(@PathVariable Long id, @Valid @RequestBody Student student) {
        if (student == null) {
            throw new BadRequestException("A student request body is required.");
        }

        Student updatedStudent = studentService.updateStudent(id, student);
        return ResponseEntity.ok(updatedStudent);
    }

    @Operation(summary = "Delete a student by ID")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStudent(@PathVariable Long id) {
        studentService.deleteStudentById(id);
        return ResponseEntity.noContent().build();
    }
}
