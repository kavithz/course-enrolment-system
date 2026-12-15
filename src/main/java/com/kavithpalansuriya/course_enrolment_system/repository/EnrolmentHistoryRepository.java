package com.kavithpalansuriya.course_enrolment_system.repository;

import java.util.List;

import com.kavithpalansuriya.course_enrolment_system.model.EnrolmentHistory;

// Defines how the service saves and reads enrolment history
public interface EnrolmentHistoryRepository {

    EnrolmentHistory saveHistory(EnrolmentHistory history);

    List<EnrolmentHistory> getHistoryByStudentId(Long studentId);

    List<EnrolmentHistory> getAllHistory();
}
