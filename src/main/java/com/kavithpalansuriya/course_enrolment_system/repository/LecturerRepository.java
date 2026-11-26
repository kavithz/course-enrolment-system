package com.kavithpalansuriya.course_enrolment_system.repository;

import java.util.List;
import java.util.Optional;

import com.kavithpalansuriya.course_enrolment_system.model.Lecturer;

public interface LecturerRepository {

    // Save a lecturer and return the saved lecturer
    Lecturer saveLecturer(Lecturer lecturer);

    // Return all lecturers
    List<Lecturer> getAllLecturers();

    // Return the lecturer if one with this ID is found
    Optional<Lecturer> findLecturerById(Long lecturerId);

    // Delete the lecturer with this ID
    void deleteLecturerById(Long lecturerId);

    // Check whether a lecturer with this ID exists
    boolean lecturerExistsById(Long lecturerId);
}
