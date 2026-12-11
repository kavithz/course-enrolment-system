package com.kavithpalansuriya.course_enrolment_system.repository;

import java.util.List;

import com.kavithpalansuriya.course_enrolment_system.model.EnrolmentHistory;

public interface EnrolmentHistoryRepository {

    // Save a history record and return it
    EnrolmentHistory saveHistory(EnrolmentHistory history);

    // Return history records for one student in chronological order
    List<EnrolmentHistory> getHistoryByStudentId(Long studentId);

    // Return all history records
    List<EnrolmentHistory> getAllHistory();
}
