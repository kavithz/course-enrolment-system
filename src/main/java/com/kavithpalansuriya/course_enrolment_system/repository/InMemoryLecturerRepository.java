package com.kavithpalansuriya.course_enrolment_system.repository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import com.kavithpalansuriya.course_enrolment_system.model.Lecturer;

// Spring creates this repository. A HashMap keeps lecturers in memory while the app runs
@Repository
public class InMemoryLecturerRepository implements LecturerRepository {
    // The lecturer ID is the HashMap key
    private final Map<Long, Lecturer> lecturers = new HashMap<>();

    // These methods save and find lecturers. They can also remove lecturers
    @Override
    public Lecturer saveLecturer(Lecturer lecturer) {
        lecturers.put(lecturer.getLecturerId(), lecturer);
        return lecturer;
    }

    @Override
    public List<Lecturer> getAllLecturers() {
        return new ArrayList<>(lecturers.values());
    }

    // Optional clearly represents a missing lecturer
    @Override
    public Optional<Lecturer> findLecturerById(Long lecturerId) {
        return Optional.ofNullable(lecturers.get(lecturerId));
    }

    @Override
    public void deleteLecturerById(Long lecturerId) {
        lecturers.remove(lecturerId);
    }

    @Override
    public boolean lecturerExistsById(Long lecturerId) {
        return lecturers.containsKey(lecturerId);
    }
}
