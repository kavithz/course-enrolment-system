package com.kavithpalansuriya.course_enrolment_system.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.kavithpalansuriya.course_enrolment_system.model.Lecturer;

class InMemoryLecturerRepositoryTest {

    @Test
    void savesLecturerAndFindsItById() {
        // Saving returns the same lecturer and makes it available by ID
        InMemoryLecturerRepository repository = new InMemoryLecturerRepository();
        Lecturer anushka = new Lecturer(
                1L, "Anushka", "Jayawardena", "anushka.jayawardena@example.lk", "Computing");

        assertSame(anushka, repository.saveLecturer(anushka));
        Lecturer foundLecturer = repository.findLecturerById(1L).orElseThrow();
        assertSame(anushka, foundLecturer);
        assertEquals(1L, foundLecturer.getLecturerId());
        assertEquals("Anushka", foundLecturer.getFirstName());
        assertEquals("Computing", foundLecturer.getDepartment());
    }

    @Test
    void retrievesAllSavedLecturers() {
        // The list contains every lecturer saved in this repository
        InMemoryLecturerRepository repository = new InMemoryLecturerRepository();
        Lecturer anushka = new Lecturer(
                1L, "Anushka", "Jayawardena", "anushka.jayawardena@example.lk", "Computing");
        Lecturer nimal = new Lecturer(
                2L, "Nimal", "Perera", "nimal.perera@example.lk", "Mathematics");
        repository.saveLecturer(anushka);
        repository.saveLecturer(nimal);

        List<Lecturer> lecturers = repository.getAllLecturers();

        assertEquals(2, lecturers.size());
        assertTrue(lecturers.contains(anushka));
        assertTrue(lecturers.contains(nimal));
    }

    @Test
    void findsLecturerWithExistingId() {
        // The returned Optional contains the lecturer stored with that ID
        InMemoryLecturerRepository repository = new InMemoryLecturerRepository();
        Lecturer anushka = new Lecturer(
                1L, "Anushka", "Jayawardena", "anushka.jayawardena@example.lk", "Computing");
        repository.saveLecturer(anushka);

        Optional<Lecturer> foundLecturer = repository.findLecturerById(1L);

        assertTrue(foundLecturer.isPresent());
        assertSame(anushka, foundLecturer.orElseThrow());
    }

    @Test
    void returnsEmptyOptionalForUnknownId() {
        // An ID that has not been saved has no matching lecturer
        InMemoryLecturerRepository repository = new InMemoryLecturerRepository();

        assertEquals(Optional.empty(), repository.findLecturerById(99L));
    }

    @Test
    void deletesLecturerById() {
        // Deleting an ID removes that lecturer from the repository
        InMemoryLecturerRepository repository = new InMemoryLecturerRepository();
        Lecturer anushka = new Lecturer(
                1L, "Anushka", "Jayawardena", "anushka.jayawardena@example.lk", "Computing");
        repository.saveLecturer(anushka);

        repository.deleteLecturerById(1L);

        assertFalse(repository.lecturerExistsById(1L));
        assertTrue(repository.getAllLecturers().isEmpty());
    }

    @Test
    void confirmsIdExistsAfterSavingLecturer() {
        // The repository reports true for an ID after its lecturer is saved
        InMemoryLecturerRepository repository = new InMemoryLecturerRepository();
        repository.saveLecturer(new Lecturer(
                1L, "Anushka", "Jayawardena", "anushka.jayawardena@example.lk", "Computing"));

        assertTrue(repository.lecturerExistsById(1L));
    }

    @Test
    void confirmsUnknownIdDoesNotExist() {
        // The repository reports false for an ID that has not been saved
        InMemoryLecturerRepository repository = new InMemoryLecturerRepository();

        assertFalse(repository.lecturerExistsById(99L));
    }

    @Test
    void storesTwoLecturersWithDifferentIds() {
        // Lecturers with different IDs remain separately available
        InMemoryLecturerRepository repository = new InMemoryLecturerRepository();
        Lecturer anushka = new Lecturer(
                1L, "Anushka", "Jayawardena", "anushka.jayawardena@example.lk", "Computing");
        Lecturer nimal = new Lecturer(
                2L, "Nimal", "Perera", "nimal.perera@example.lk", "Mathematics");
        repository.saveLecturer(anushka);
        repository.saveLecturer(nimal);

        assertSame(anushka, repository.findLecturerById(1L).orElseThrow());
        assertSame(nimal, repository.findLecturerById(2L).orElseThrow());
    }

    @Test
    void savingLecturerWithDuplicateIdReplacesPreviousLecturer() {
        // Saving a second lecturer with the same ID replaces the first one
        InMemoryLecturerRepository repository = new InMemoryLecturerRepository();
        Lecturer firstLecturer = new Lecturer(
                1L, "Anushka", "Jayawardena", "anushka.jayawardena@example.lk", "Computing");
        Lecturer replacement = new Lecturer(
                1L, "Nimal", "Perera", "nimal.perera@example.lk", "Mathematics");
        repository.saveLecturer(firstLecturer);

        repository.saveLecturer(replacement);

        assertSame(replacement, repository.findLecturerById(1L).orElseThrow());
        assertEquals(1, repository.getAllLecturers().size());
    }

    @Test
    void clearingReturnedListDoesNotRemoveSavedLecturers() {
        // Clearing the returned list does not clear the repository
        InMemoryLecturerRepository repository = new InMemoryLecturerRepository();
        Lecturer anushka = new Lecturer(
                1L, "Anushka", "Jayawardena", "anushka.jayawardena@example.lk", "Computing");
        Lecturer nimal = new Lecturer(
                2L, "Nimal", "Perera", "nimal.perera@example.lk", "Mathematics");
        repository.saveLecturer(anushka);
        repository.saveLecturer(nimal);
        List<Lecturer> lecturers = repository.getAllLecturers();

        lecturers.clear();

        assertSame(anushka, repository.findLecturerById(1L).orElseThrow());
        assertSame(nimal, repository.findLecturerById(2L).orElseThrow());
    }

    @Test
    void deletingMissingIdDoesNotRemoveSavedLecturers() {
        // Deleting an ID that is not present leaves other lecturers untouched
        InMemoryLecturerRepository repository = new InMemoryLecturerRepository();
        Lecturer anushka = new Lecturer(
                1L, "Anushka", "Jayawardena", "anushka.jayawardena@example.lk", "Computing");
        repository.saveLecturer(anushka);

        repository.deleteLecturerById(99L);

        assertSame(anushka, repository.findLecturerById(1L).orElseThrow());
    }
}
