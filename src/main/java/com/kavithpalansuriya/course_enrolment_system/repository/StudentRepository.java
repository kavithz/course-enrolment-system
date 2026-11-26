package com.kavithpalansuriya.course_enrolment_system.repository;

import java.util.List;
import java.util.Optional;

import com.kavithpalansuriya.course_enrolment_system.model.Student;

public interface StudentRepository {

    // Save a student and return the saved student
    Student saveStudent(Student student);

    // Return all students
    List<Student> getAllStudents();

    // Return the student if one with this ID is found
    Optional<Student> findStudentById(Long studentId);

    // Delete the student with this ID
    void deleteStudentById(Long studentId);

    // Check whether a student with this ID exists
    boolean studentExistsById(Long studentId);
}
