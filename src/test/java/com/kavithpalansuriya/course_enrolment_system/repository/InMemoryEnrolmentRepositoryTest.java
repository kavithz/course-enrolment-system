package com.kavithpalansuriya.course_enrolment_system.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.kavithpalansuriya.course_enrolment_system.model.Enrolment;
import com.kavithpalansuriya.course_enrolment_system.model.Module;
import com.kavithpalansuriya.course_enrolment_system.model.Student;

class InMemoryEnrolmentRepositoryTest {

    @Test
    void savesEnrolmentAndFindsItById() {
        // Saving returns the same enrolment and makes it available by ID
        InMemoryEnrolmentRepository repository = new InMemoryEnrolmentRepository();
        Enrolment enrolment = createEnrolment(
                1L, 101L, "Kasun", "Perera", 201L, "ICT101", "Programming");

        assertSame(enrolment, repository.saveEnrolment(enrolment));
        Enrolment found = repository.findEnrolmentById(1L).orElseThrow();
        assertSame(enrolment, found);
        assertEquals(1L, found.getEnrolmentId());
        assertEquals("Kasun", found.getStudent().getFirstName());
        assertEquals("ICT101", found.getModule().getModuleCode());
        assertEquals(Enrolment.Status.ENROLLED, found.getStatus());
    }

    @Test
    void retrievesAllSavedEnrolments() {
        // The list contains every enrolment saved in this repository
        InMemoryEnrolmentRepository repository = new InMemoryEnrolmentRepository();
        Enrolment kasun = createEnrolment(
                1L, 101L, "Kasun", "Perera", 201L, "ICT101", "Programming");
        Enrolment nethmi = createEnrolment(
                2L, 102L, "Nethmi", "Fernando", 202L, "MAT201", "Mathematics");
        repository.saveEnrolment(kasun);
        repository.saveEnrolment(nethmi);

        List<Enrolment> enrolments = repository.getAllEnrolments();

        assertEquals(2, enrolments.size());
        assertTrue(enrolments.contains(kasun));
        assertTrue(enrolments.contains(nethmi));
    }

    @Test
    void findsEnrolmentWithExistingId() {
        // The returned Optional contains the enrolment stored with that ID
        InMemoryEnrolmentRepository repository = new InMemoryEnrolmentRepository();
        Enrolment enrolment = createEnrolment(
                1L, 101L, "Kasun", "Perera", 201L, "ICT101", "Programming");
        repository.saveEnrolment(enrolment);

        Optional<Enrolment> foundEnrolment = repository.findEnrolmentById(1L);

        assertTrue(foundEnrolment.isPresent());
        assertSame(enrolment, foundEnrolment.orElseThrow());
    }

    @Test
    void returnsEmptyOptionalForUnknownId() {
        // An ID that has not been saved has no matching enrolment
        InMemoryEnrolmentRepository repository = new InMemoryEnrolmentRepository();

        assertEquals(Optional.empty(), repository.findEnrolmentById(99L));
    }

    @Test
    void deletesEnrolmentById() {
        // Deleting an ID removes that enrolment from the repository
        InMemoryEnrolmentRepository repository = new InMemoryEnrolmentRepository();
        Enrolment enrolment = createEnrolment(
                1L, 101L, "Kasun", "Perera", 201L, "ICT101", "Programming");
        repository.saveEnrolment(enrolment);

        repository.deleteEnrolmentById(1L);

        assertFalse(repository.enrolmentExistsById(1L));
        assertTrue(repository.getAllEnrolments().isEmpty());
    }

    @Test
    void confirmsIdExistsAfterSavingEnrolment() {
        // The repository reports true for an ID after its enrolment is saved
        InMemoryEnrolmentRepository repository = new InMemoryEnrolmentRepository();
        repository.saveEnrolment(createEnrolment(
                1L, 101L, "Kasun", "Perera", 201L, "ICT101", "Programming"));

        assertTrue(repository.enrolmentExistsById(1L));
    }

    @Test
    void confirmsUnknownIdDoesNotExist() {
        // The repository reports false for an ID that has not been saved
        InMemoryEnrolmentRepository repository = new InMemoryEnrolmentRepository();

        assertFalse(repository.enrolmentExistsById(99L));
    }

    @Test
    void storesTwoEnrolmentsWithDifferentIds() {
        // Enrolments with different IDs remain separately available
        InMemoryEnrolmentRepository repository = new InMemoryEnrolmentRepository();
        Enrolment kasun = createEnrolment(
                1L, 101L, "Kasun", "Perera", 201L, "ICT101", "Programming");
        Enrolment nethmi = createEnrolment(
                2L, 102L, "Nethmi", "Fernando", 202L, "MAT201", "Mathematics");
        repository.saveEnrolment(kasun);
        repository.saveEnrolment(nethmi);

        assertSame(kasun, repository.findEnrolmentById(1L).orElseThrow());
        assertSame(nethmi, repository.findEnrolmentById(2L).orElseThrow());
    }

    @Test
    void savingEnrolmentWithDuplicateIdReplacesPreviousEnrolment() {
        // Saving a second enrolment with the same ID replaces the first one
        InMemoryEnrolmentRepository repository = new InMemoryEnrolmentRepository();
        Enrolment firstEnrolment = createEnrolment(
                1L, 101L, "Kasun", "Perera", 201L, "ICT101", "Programming");
        Enrolment replacement = createEnrolment(
                1L, 102L, "Nethmi", "Fernando", 202L, "MAT201", "Mathematics");
        repository.saveEnrolment(firstEnrolment);

        repository.saveEnrolment(replacement);

        assertSame(replacement, repository.findEnrolmentById(1L).orElseThrow());
        assertEquals(1, repository.getAllEnrolments().size());
    }

    @Test
    void clearingReturnedListDoesNotRemoveSavedEnrolments() {
        // Clearing the returned list does not clear the repository
        InMemoryEnrolmentRepository repository = new InMemoryEnrolmentRepository();
        Enrolment kasun = createEnrolment(
                1L, 101L, "Kasun", "Perera", 201L, "ICT101", "Programming");
        Enrolment nethmi = createEnrolment(
                2L, 102L, "Nethmi", "Fernando", 202L, "MAT201", "Mathematics");
        repository.saveEnrolment(kasun);
        repository.saveEnrolment(nethmi);
        List<Enrolment> enrolments = repository.getAllEnrolments();

        enrolments.clear();

        assertSame(kasun, repository.findEnrolmentById(1L).orElseThrow());
        assertSame(nethmi, repository.findEnrolmentById(2L).orElseThrow());
    }

    @Test
    void deletingMissingIdDoesNotRemoveSavedEnrolments() {
        // Deleting an ID that is not present leaves other enrolments untouched
        InMemoryEnrolmentRepository repository = new InMemoryEnrolmentRepository();
        Enrolment enrolment = createEnrolment(
                1L, 101L, "Kasun", "Perera", 201L, "ICT101", "Programming");
        repository.saveEnrolment(enrolment);

        repository.deleteEnrolmentById(99L);

        assertSame(enrolment, repository.findEnrolmentById(1L).orElseThrow());
    }

    private Enrolment createEnrolment(
            Long enrolmentId,
            Long studentId,
            String firstName,
            String lastName,
            Long moduleId,
            String moduleCode,
            String moduleName) {
        Student student = new Student(
                studentId, firstName, lastName, firstName.toLowerCase() + "." + lastName.toLowerCase() + "@example.lk");
        Module module = new Module(moduleId, moduleCode, moduleName, 100, 3);

        return new Enrolment(
                enrolmentId, student, module, LocalDate.of(2026, 1, 15), Enrolment.Status.ENROLLED);
    }
}
