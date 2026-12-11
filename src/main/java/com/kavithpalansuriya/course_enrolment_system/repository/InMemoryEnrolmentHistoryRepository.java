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

@Repository
public class InMemoryEnrolmentHistoryRepository implements EnrolmentHistoryRepository {
    // Stores history records by their history ID
    private final Map<Long, EnrolmentHistory> historyRecords = new HashMap<>();

    @Override
    public EnrolmentHistory saveHistory(EnrolmentHistory history) {
        historyRecords.put(history.getHistoryId(), history);
        return history;
    }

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
