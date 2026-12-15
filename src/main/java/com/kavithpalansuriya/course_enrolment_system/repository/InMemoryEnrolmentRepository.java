package com.kavithpalansuriya.course_enrolment_system.repository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import com.kavithpalansuriya.course_enrolment_system.model.Enrolment;

// Spring creates this repository. A HashMap keeps enrolments in memory while the app runs
@Repository
public class InMemoryEnrolmentRepository implements EnrolmentRepository {
    // The enrolment ID is the HashMap key
    private final Map<Long, Enrolment> enrolments = new HashMap<>();

    // These methods save and find enrolments. They can also remove enrolments
    @Override
    public Enrolment saveEnrolment(Enrolment enrolment) {
        enrolments.put(enrolment.getEnrolmentId(), enrolment);
        return enrolment;
    }

    @Override
    public List<Enrolment> getAllEnrolments() {
        return new ArrayList<>(enrolments.values());
    }

    // Optional clearly represents a missing enrolment
    @Override
    public Optional<Enrolment> findEnrolmentById(Long enrolmentId) {
        return Optional.ofNullable(enrolments.get(enrolmentId));
    }

    @Override
    public void deleteEnrolmentById(Long enrolmentId) {
        enrolments.remove(enrolmentId);
    }

    @Override
    public boolean enrolmentExistsById(Long enrolmentId) {
        return enrolments.containsKey(enrolmentId);
    }
}
