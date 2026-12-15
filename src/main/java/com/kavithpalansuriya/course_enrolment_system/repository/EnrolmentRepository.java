package com.kavithpalansuriya.course_enrolment_system.repository;

import java.util.List;
import java.util.Optional;

import com.kavithpalansuriya.course_enrolment_system.model.Enrolment;

// Defines how the service saves and reads enrolments
public interface EnrolmentRepository {

    Enrolment saveEnrolment(Enrolment enrolment);

    List<Enrolment> getAllEnrolments();

    // Optional shows when an enrolment may not be found
    Optional<Enrolment> findEnrolmentById(Long enrolmentId);

    void deleteEnrolmentById(Long enrolmentId);

    boolean enrolmentExistsById(Long enrolmentId);
}
