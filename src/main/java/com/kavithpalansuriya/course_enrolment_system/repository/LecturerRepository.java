package com.kavithpalansuriya.course_enrolment_system.repository;

import java.util.List;
import java.util.Optional;

import com.kavithpalansuriya.course_enrolment_system.model.Lecturer;

// Defines how the service saves and reads lecturers
public interface LecturerRepository {

    Lecturer saveLecturer(Lecturer lecturer);

    List<Lecturer> getAllLecturers();

    // Optional shows when a lecturer may not be found
    Optional<Lecturer> findLecturerById(Long lecturerId);

    void deleteLecturerById(Long lecturerId);

    boolean lecturerExistsById(Long lecturerId);
}
