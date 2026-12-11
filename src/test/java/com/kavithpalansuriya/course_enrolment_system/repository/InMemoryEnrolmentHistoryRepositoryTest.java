package com.kavithpalansuriya.course_enrolment_system.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.kavithpalansuriya.course_enrolment_system.model.Enrolment;
import com.kavithpalansuriya.course_enrolment_system.model.EnrolmentHistory;

class InMemoryEnrolmentHistoryRepositoryTest {

    @Test
    void savesHistoryAndRetrievesItByStudentId() {
        // Saving returns the same record and makes it available for the student
        InMemoryEnrolmentHistoryRepository repository = new InMemoryEnrolmentHistoryRepository();
        LocalDateTime eventTimestamp = LocalDateTime.of(2026, 1, 15, 9, 30);
        EnrolmentHistory history = createHistory(
                1L, 10L, 101L, 201L, "SLICT101", "Computing Fundamentals",
                EnrolmentHistory.EventType.CREATED, Enrolment.Status.ENROLLED, eventTimestamp);

        assertSame(history, repository.saveHistory(history));

        List<EnrolmentHistory> studentHistory = repository.getHistoryByStudentId(101L);
        assertEquals(1, studentHistory.size());
        EnrolmentHistory found = studentHistory.get(0);
        assertSame(history, found);
        assertEquals(1L, found.getHistoryId());
        assertEquals(10L, found.getEnrolmentId());
        assertEquals(101L, found.getStudentId());
        assertEquals(201L, found.getModuleId());
        assertEquals("SLICT101", found.getModuleCode());
        assertEquals("Computing Fundamentals", found.getModuleName());
        assertEquals(EnrolmentHistory.EventType.CREATED, found.getEventType());
        assertEquals(Enrolment.Status.ENROLLED, found.getEnrolmentStatus());
        assertEquals(eventTimestamp, found.getEventTimestamp());
    }

    @Test
    void retrievesOnlyHistoryForTheRequestedStudent() {
        // Records for other students are not included
        InMemoryEnrolmentHistoryRepository repository = new InMemoryEnrolmentHistoryRepository();
        EnrolmentHistory kasunFirst = createHistory(
                1L, 10L, 101L, 201L, "SLICT101", "Computing Fundamentals",
                EnrolmentHistory.EventType.CREATED, Enrolment.Status.ENROLLED,
                LocalDateTime.of(2026, 1, 15, 9, 30));
        EnrolmentHistory nethmi = createHistory(
                2L, 11L, 102L, 202L, "SLMAT201", "Applied Mathematics",
                EnrolmentHistory.EventType.CREATED, Enrolment.Status.WAITING,
                LocalDateTime.of(2026, 1, 16, 10, 0));
        EnrolmentHistory kasunSecond = createHistory(
                3L, 10L, 101L, 201L, "SLICT101", "Computing Fundamentals",
                EnrolmentHistory.EventType.DELETED, Enrolment.Status.ENROLLED,
                LocalDateTime.of(2026, 1, 17, 11, 0));
        repository.saveHistory(kasunFirst);
        repository.saveHistory(nethmi);
        repository.saveHistory(kasunSecond);

        List<EnrolmentHistory> studentHistory = repository.getHistoryByStudentId(101L);

        assertEquals(2, studentHistory.size());
        assertTrue(studentHistory.contains(kasunFirst));
        assertTrue(studentHistory.contains(kasunSecond));
        assertTrue(studentHistory.stream().noneMatch(history -> history.getStudentId().equals(102L)));
    }

    @Test
    void retrievesStudentHistoryInChronologicalOrder() {
        InMemoryEnrolmentHistoryRepository repository = new InMemoryEnrolmentHistoryRepository();
        LocalDateTime oldestTimestamp = LocalDateTime.of(2026, 1, 15, 9, 30);
        LocalDateTime middleTimestamp = LocalDateTime.of(2026, 1, 16, 10, 0);
        LocalDateTime newestTimestamp = LocalDateTime.of(2026, 1, 17, 11, 0);
        EnrolmentHistory newest = createHistory(
                1L, 10L, 101L, 201L, "SLICT101", "Computing Fundamentals",
                EnrolmentHistory.EventType.DELETED, Enrolment.Status.ENROLLED, newestTimestamp);
        EnrolmentHistory oldest = createHistory(
                3L, 10L, 101L, 201L, "SLICT101", "Computing Fundamentals",
                EnrolmentHistory.EventType.CREATED, Enrolment.Status.ENROLLED, oldestTimestamp);
        EnrolmentHistory middle = createHistory(
                2L, 10L, 101L, 201L, "SLICT101", "Computing Fundamentals",
                EnrolmentHistory.EventType.DELETED, Enrolment.Status.ENROLLED, middleTimestamp);
        repository.saveHistory(newest);
        repository.saveHistory(oldest);
        repository.saveHistory(middle);

        assertEquals(List.of(oldest, middle, newest), repository.getHistoryByStudentId(101L));
    }

    @Test
    void ordersStudentHistoryByHistoryIdWhenTimestampsAreEqual() {
        InMemoryEnrolmentHistoryRepository repository = new InMemoryEnrolmentHistoryRepository();
        LocalDateTime eventTimestamp = LocalDateTime.of(2026, 1, 15, 9, 30);
        EnrolmentHistory third = createHistory(
                3L, 10L, 101L, 201L, "SLICT101", "Computing Fundamentals",
                EnrolmentHistory.EventType.DELETED, Enrolment.Status.ENROLLED, eventTimestamp);
        EnrolmentHistory first = createHistory(
                1L, 10L, 101L, 201L, "SLICT101", "Computing Fundamentals",
                EnrolmentHistory.EventType.CREATED, Enrolment.Status.ENROLLED, eventTimestamp);
        EnrolmentHistory second = createHistory(
                2L, 10L, 101L, 201L, "SLICT101", "Computing Fundamentals",
                EnrolmentHistory.EventType.DELETED, Enrolment.Status.ENROLLED, eventTimestamp);
        repository.saveHistory(third);
        repository.saveHistory(first);
        repository.saveHistory(second);

        assertEquals(List.of(first, second, third), repository.getHistoryByStudentId(101L));
    }

    @Test
    void retrievesAllSavedHistoryRecords() {
        // The list contains every history record saved in this repository
        InMemoryEnrolmentHistoryRepository repository = new InMemoryEnrolmentHistoryRepository();
        EnrolmentHistory kasun = createHistory(
                1L, 10L, 101L, 201L, "SLICT101", "Computing Fundamentals",
                EnrolmentHistory.EventType.CREATED, Enrolment.Status.ENROLLED,
                LocalDateTime.of(2026, 1, 15, 9, 30));
        EnrolmentHistory nethmi = createHistory(
                2L, 11L, 102L, 202L, "SLMAT201", "Applied Mathematics",
                EnrolmentHistory.EventType.CREATED, Enrolment.Status.WAITING,
                LocalDateTime.of(2026, 1, 16, 10, 0));
        repository.saveHistory(kasun);
        repository.saveHistory(nethmi);

        List<EnrolmentHistory> allHistory = repository.getAllHistory();

        assertEquals(2, allHistory.size());
        assertTrue(allHistory.contains(kasun));
        assertTrue(allHistory.contains(nethmi));
    }

    @Test
    void returnsEmptyListWhenStudentHasNoHistory() {
        // A student without records has an empty history list
        InMemoryEnrolmentHistoryRepository repository = new InMemoryEnrolmentHistoryRepository();
        repository.saveHistory(createHistory(
                1L, 10L, 101L, 201L, "SLICT101", "Computing Fundamentals",
                EnrolmentHistory.EventType.CREATED, Enrolment.Status.ENROLLED,
                LocalDateTime.of(2026, 1, 15, 9, 30)));

        assertTrue(repository.getHistoryByStudentId(102L).isEmpty());
    }

    @Test
    void returnsEmptyListsWhenRepositoryHasNoRecords() {
        // An empty repository has no records for any student
        InMemoryEnrolmentHistoryRepository repository = new InMemoryEnrolmentHistoryRepository();

        assertTrue(repository.getHistoryByStudentId(101L).isEmpty());
        assertTrue(repository.getAllHistory().isEmpty());
    }

    private EnrolmentHistory createHistory(
            Long historyId,
            Long enrolmentId,
            Long studentId,
            Long moduleId,
            String moduleCode,
            String moduleName,
            EnrolmentHistory.EventType eventType,
            Enrolment.Status enrolmentStatus,
            LocalDateTime eventTimestamp) {
        return new EnrolmentHistory(
                historyId, enrolmentId, studentId, moduleId, moduleCode, moduleName,
                eventType, enrolmentStatus, eventTimestamp);
    }
}
