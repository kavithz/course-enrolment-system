package com.kavithpalansuriya.course_enrolment_system.repository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import com.kavithpalansuriya.course_enrolment_system.model.Student;

// Spring creates this repository. A HashMap keeps students in memory while the app runs
@Repository
public class InMemoryStudentRepository implements StudentRepository {
    // The student ID is the HashMap key
    private final Map<Long, Student> students = new HashMap<>();

    // These methods save and find students. They can also remove students
    @Override
    public Student saveStudent(Student student) {
        students.put(student.getStudentId(), student);
        return student;
    }

    @Override
    public List<Student> getAllStudents() {
        return new ArrayList<>(students.values());
    }

    // Optional clearly represents a missing student
    @Override
    public Optional<Student> findStudentById(Long studentId) {
        return Optional.ofNullable(students.get(studentId));
    }

    @Override
    public void deleteStudentById(Long studentId) {
        students.remove(studentId);
    }

    @Override
    public boolean studentExistsById(Long studentId) {
        return students.containsKey(studentId);
    }
}
