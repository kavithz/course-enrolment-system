package com.kavithpalansuriya.course_enrolment_system.repository;

import java.util.List;
import java.util.Optional;

import com.kavithpalansuriya.course_enrolment_system.model.Enrolment;

public interface EnrolmentRepository {

    // Save an enrolment and return the saved enrolment
    Enrolment saveEnrolment(Enrolment enrolment);

    // Return all enrolments
    List<Enrolment> getAllEnrolments();

    // Return the enrolment if one with this ID is found
    Optional<Enrolment> findEnrolmentById(Long enrolmentId);

    // Delete the enrolment with this ID
    void deleteEnrolmentById(Long enrolmentId);

    // Check whether an enrolment with this ID exists
    boolean enrolmentExistsById(Long enrolmentId);
}
