package com.kavithpalansuriya.course_enrolment_system.repository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import org.springframework.stereotype.Repository;

import com.kavithpalansuriya.course_enrolment_system.model.EnrolmentHistory;

// Spring creates this repository. A HashMap keeps history in memory while the app runs
@Repository
public class InMemoryEnrolmentHistoryRepository implements EnrolmentHistoryRepository {
    // The history ID is the HashMap key
    private final Map<Long, EnrolmentHistory> historyRecords = new HashMap<>();

    @Override
    public EnrolmentHistory saveHistory(EnrolmentHistory history) {
        historyRecords.put(history.getHistoryId(), history);
        return history;
    }

    // Java Streams find one student's records and sort them by time
    @Override
    public List<EnrolmentHistory> getHistoryByStudentId(Long studentId) {
        return historyRecords.values().stream()
                .filter(Objects::nonNull)
                .filter(history -> Objects.equals(history.getStudentId(), studentId))
                .sorted(Comparator
                        .comparing(
                                EnrolmentHistory::getEventTimestamp,
                                Comparator.nullsLast(Comparator.naturalOrder()))
                        .thenComparing(
                                EnrolmentHistory::getHistoryId,
                                Comparator.nullsLast(Comparator.naturalOrder())))
                .collect(Collectors.toList());
    }

    @Override
    public List<EnrolmentHistory> getAllHistory() {
        return new ArrayList<>(historyRecords.values());
    }
}
