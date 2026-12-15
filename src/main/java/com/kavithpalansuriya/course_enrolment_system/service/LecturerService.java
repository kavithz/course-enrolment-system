package com.kavithpalansuriya.course_enrolment_system.service;

import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.kavithpalansuriya.course_enrolment_system.exception.BadRequestException;
import com.kavithpalansuriya.course_enrolment_system.exception.ConflictException;
import com.kavithpalansuriya.course_enrolment_system.exception.NotFoundException;
import com.kavithpalansuriya.course_enrolment_system.model.Lecturer;
import com.kavithpalansuriya.course_enrolment_system.repository.LecturerRepository;

// Applies lecturer business rules and delegates storage to the repository
@Service
public class LecturerService {
    private final LecturerRepository lecturerRepository;

    // Constructor injection keeps persistence separate from lecturer business logic
    public LecturerService(LecturerRepository lecturerRepository) {
        this.lecturerRepository = lecturerRepository;
    }

    // Check for duplicate IDs when creating a lecturer. Updates must use the same ID in the path and body
    public Lecturer saveLecturer(Lecturer lecturer) {
        return lecturerRepository.saveLecturer(lecturer);
    }

    public Lecturer createLecturer(Lecturer lecturer) {
        if (lecturerExistsById(lecturer.getLecturerId())) {
            throw new ConflictException(
                    "A lecturer with ID " + lecturer.getLecturerId() + " already exists.");
        }

        return saveLecturer(lecturer);
    }

    public Lecturer updateLecturer(Long lecturerId, Lecturer lecturer) {
        if (!lecturerExistsById(lecturerId)) {
            throw new NotFoundException("Lecturer with ID " + lecturerId + " was not found.");
        }
        if (!lecturerId.equals(lecturer.getLecturerId())) {
            throw new BadRequestException("The lecturer ID in the body must match the URL ID.");
        }

        return saveLecturer(lecturer);
    }

    public List<Lecturer> getAllLecturers() {
        return lecturerRepository.getAllLecturers();
    }

    // Java Streams find lecturers by name or department without case sensitivity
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

    // Java Streams count all lecturers
    public long getTotalLecturerCount() {
        return lecturerRepository.getAllLecturers().stream().count();
    }

    // Optional shows when a lecturer may not be found
    public Optional<Lecturer> findLecturerById(Long lecturerId) {
        return lecturerRepository.findLecturerById(lecturerId);
    }

    // Check that the lecturer exists before deleting it
    public void deleteLecturerById(Long lecturerId) {
        if (!lecturerExistsById(lecturerId)) {
            throw new NotFoundException("Lecturer with ID " + lecturerId + " was not found.");
        }

        lecturerRepository.deleteLecturerById(lecturerId);
    }

    public boolean lecturerExistsById(Long lecturerId) {
        return lecturerRepository.lecturerExistsById(lecturerId);
    }

    private boolean containsIgnoreCase(String value, String searchTerm) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(searchTerm);
    }
}
