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
import com.kavithpalansuriya.course_enrolment_system.exception.ConflictException;
import com.kavithpalansuriya.course_enrolment_system.exception.NotFoundException;
import com.kavithpalansuriya.course_enrolment_system.model.Student;
import com.kavithpalansuriya.course_enrolment_system.service.EnrolmentService;
import com.kavithpalansuriya.course_enrolment_system.service.StudentService;

import io.swagger.v3.oas.annotations.Operation;

@RestController
@RequestMapping("/students")
public class StudentController {
    private final StudentService studentService;
    private final EnrolmentService enrolmentService;

    public StudentController(StudentService studentService, EnrolmentService enrolmentService) {
        this.studentService = studentService;
        this.enrolmentService = enrolmentService;
    }

    @Operation(summary = "Create a student")
    @PostMapping
    public ResponseEntity<?> createStudent(@Valid @RequestBody Student student) {
        if (student == null || student.getStudentId() == null) {
            throw new BadRequestException("A student ID is required.");
        }
        if (studentService.studentExistsById(student.getStudentId())) {
            throw new ConflictException(
                    "A student with ID " + student.getStudentId() + " already exists.");
        }

        Student savedStudent = studentService.saveStudent(student);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedStudent);
    }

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

    @Operation(summary = "Get a student by ID")
    @GetMapping("/{id}")
    public ResponseEntity<?> getStudentById(@PathVariable Long id) {
        Student student = studentService.findStudentById(id)
                .orElseThrow(() -> new NotFoundException("Student with ID " + id + " was not found."));
        return ResponseEntity.ok(student);
    }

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

    @Operation(summary = "Update an existing student")
    @PutMapping("/{id}")
    public ResponseEntity<?> updateStudent(@PathVariable Long id, @Valid @RequestBody Student student) {
        if (!studentService.studentExistsById(id)) {
            throw new NotFoundException("Student with ID " + id + " was not found.");
        }
        if (student == null) {
            throw new BadRequestException("A student request body is required.");
        }
        if (!id.equals(student.getStudentId())) {
            throw new BadRequestException("The student ID in the body must match the URL ID.");
        }

        Student updatedStudent = studentService.saveStudent(student);
        return ResponseEntity.ok(updatedStudent);
    }

    @Operation(summary = "Delete a student by ID")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStudent(@PathVariable Long id) {
        if (!studentService.studentExistsById(id)) {
            throw new NotFoundException("Student with ID " + id + " was not found.");
        }

        studentService.deleteStudentById(id);
        return ResponseEntity.noContent().build();
    }
}
