package com.kavithpalansuriya.course_enrolment_system.service;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Objects;

import org.springframework.stereotype.Service;

import com.kavithpalansuriya.course_enrolment_system.exception.BadRequestException;
import com.kavithpalansuriya.course_enrolment_system.exception.ConflictException;
import com.kavithpalansuriya.course_enrolment_system.exception.NotFoundException;
import com.kavithpalansuriya.course_enrolment_system.model.Student;
import com.kavithpalansuriya.course_enrolment_system.repository.StudentRepository;

// Applies student business rules and delegates storage to the repository
@Service
public class StudentService {
    private final StudentRepository studentRepository;

    // Constructor injection keeps persistence separate from student business logic
    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    // Check for duplicate IDs when creating a student. Updates must use the same ID in the path and body
    public Student saveStudent(Student student) {
        return studentRepository.saveStudent(student);
    }

    public Student createStudent(Student student) {
        if (studentExistsById(student.getStudentId())) {
            throw new ConflictException(
                    "A student with ID " + student.getStudentId() + " already exists.");
        }

        return saveStudent(student);
    }

    public Student updateStudent(Long studentId, Student student) {
        if (!studentExistsById(studentId)) {
            throw new NotFoundException("Student with ID " + studentId + " was not found.");
        }
        if (!studentId.equals(student.getStudentId())) {
            throw new BadRequestException("The student ID in the body must match the URL ID.");
        }

        return saveStudent(student);
    }

    public List<Student> getAllStudents() {
        return studentRepository.getAllStudents();
    }

    // Java Streams find students by first or last name without case sensitivity
    public List<Student> searchStudentsByName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Search name must not be blank.");
        }

        String searchTerm = name.trim().toLowerCase(Locale.ROOT);
        return studentRepository.getAllStudents().stream()
                .filter(Objects::nonNull)
                .filter(student -> containsIgnoreCase(student.getFirstName(), searchTerm)
                        || containsIgnoreCase(student.getLastName(), searchTerm))
                .toList();
    }

    // Java Streams count all students
    public long getTotalStudentCount() {
        return studentRepository.getAllStudents().stream().count();
    }

    // Optional shows when a student may not be found
    public Optional<Student> findStudentById(Long studentId) {
        return studentRepository.findStudentById(studentId);
    }

    // Check that the student exists before deleting it
    public void deleteStudentById(Long studentId) {
        if (!studentExistsById(studentId)) {
            throw new NotFoundException("Student with ID " + studentId + " was not found.");
        }

        studentRepository.deleteStudentById(studentId);
    }

    public boolean studentExistsById(Long studentId) {
        return studentRepository.studentExistsById(studentId);
    }

    private boolean containsIgnoreCase(String value, String searchTerm) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(searchTerm);
    }
}
