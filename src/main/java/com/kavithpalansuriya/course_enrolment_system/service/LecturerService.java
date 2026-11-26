package com.kavithpalansuriya.course_enrolment_system.service;

import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.kavithpalansuriya.course_enrolment_system.model.Lecturer;
import com.kavithpalansuriya.course_enrolment_system.repository.LecturerRepository;

@Service
public class LecturerService {
    private final LecturerRepository lecturerRepository;

    public LecturerService(LecturerRepository lecturerRepository) {
        this.lecturerRepository = lecturerRepository;
    }

    public Lecturer saveLecturer(Lecturer lecturer) {
        return lecturerRepository.saveLecturer(lecturer);
    }

    public List<Lecturer> getAllLecturers() {
        return lecturerRepository.getAllLecturers();
    }

    public List<Lecturer> searchLecturersByName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Search name must not be blank.");
        }

        String searchTerm = name.trim().toLowerCase(Locale.ROOT);
        return lecturerRepository.getAllLecturers().stream()
                .filter(Objects::nonNull)
                .filter(lecturer -> containsIgnoreCase(lecturer.getFirstName(), searchTerm)
                        || containsIgnoreCase(lecturer.getLastName(), searchTerm)
                        || containsIgnoreCase(lecturer.getDepartment(), searchTerm))
                .toList();
    }

    public long getTotalLecturerCount() {
        return lecturerRepository.getAllLecturers().stream().count();
    }

    public Optional<Lecturer> findLecturerById(Long lecturerId) {
        return lecturerRepository.findLecturerById(lecturerId);
    }

    public void deleteLecturerById(Long lecturerId) {
        lecturerRepository.deleteLecturerById(lecturerId);
    }

    public boolean lecturerExistsById(Long lecturerId) {
        return lecturerRepository.lecturerExistsById(lecturerId);
    }

    private boolean containsIgnoreCase(String value, String searchTerm) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(searchTerm);
    }
}
