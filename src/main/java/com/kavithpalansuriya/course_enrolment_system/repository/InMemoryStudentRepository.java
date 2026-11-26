package com.kavithpalansuriya.course_enrolment_system.repository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import com.kavithpalansuriya.course_enrolment_system.model.Student;

@Repository
public class InMemoryStudentRepository implements StudentRepository {
    private final Map<Long, Student> students = new HashMap<>();

    @Override
    public Student saveStudent(Student student) {
        students.put(student.getStudentId(), student);
        return student;
    }

    @Override
    public List<Student> getAllStudents() {
        return new ArrayList<>(students.values());
    }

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
