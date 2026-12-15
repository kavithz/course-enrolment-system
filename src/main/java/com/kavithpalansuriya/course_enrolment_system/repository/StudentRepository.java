package com.kavithpalansuriya.course_enrolment_system.repository;

import java.util.List;
import java.util.Optional;

import com.kavithpalansuriya.course_enrolment_system.model.Student;

// Defines how the service saves and reads students
public interface StudentRepository {

    Student saveStudent(Student student);

    List<Student> getAllStudents();

    // Optional shows when a student may not be found
    Optional<Student> findStudentById(Long studentId);

    void deleteStudentById(Long studentId);

    boolean studentExistsById(Long studentId);
}
