package com.kavithpalansuriya.course_enrolment_system.repository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import com.kavithpalansuriya.course_enrolment_system.model.Lecturer;

@Repository
public class InMemoryLecturerRepository implements LecturerRepository {
    private final Map<Long, Lecturer> lecturers = new HashMap<>();

    @Override
    public Lecturer saveLecturer(Lecturer lecturer) {
        lecturers.put(lecturer.getLecturerId(), lecturer);
        return lecturer;
    }

    @Override
    public List<Lecturer> getAllLecturers() {
        return new ArrayList<>(lecturers.values());
    }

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
