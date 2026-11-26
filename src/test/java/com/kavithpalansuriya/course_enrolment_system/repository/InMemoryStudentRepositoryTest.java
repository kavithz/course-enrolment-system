package com.kavithpalansuriya.course_enrolment_system.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.kavithpalansuriya.course_enrolment_system.model.Student;

class InMemoryStudentRepositoryTest {

    @Test
    void savesStudentAndFindsItById() {
        // Saving returns the same student and makes it available by ID
        InMemoryStudentRepository repository = new InMemoryStudentRepository();
        Student kasun = new Student(1L, "Kasun", "Perera", "kasun@example.lk");

        assertSame(kasun, repository.saveStudent(kasun));
        assertSame(kasun, repository.findStudentById(1L).orElseThrow());
    }

    @Test
    void retrievesAllSavedStudents() {
        // The list contains every student saved in this repository
        InMemoryStudentRepository repository = new InMemoryStudentRepository();
        Student kasun = new Student(1L, "Kasun", "Perera", "kasun@example.lk");
        Student nethmi = new Student(2L, "Nethmi", "Fernando", "nethmi@example.lk");
        repository.saveStudent(kasun);
        repository.saveStudent(nethmi);

        List<Student> students = repository.getAllStudents();

        assertEquals(2, students.size());
        assertTrue(students.contains(kasun));
        assertTrue(students.contains(nethmi));
    }

    @Test
    void findsStudentWithExistingId() {
        // The returned Optional contains the student stored with that ID
        InMemoryStudentRepository repository = new InMemoryStudentRepository();
        Student kasun = new Student(1L, "Kasun", "Perera", "kasun@example.lk");
        repository.saveStudent(kasun);

        Optional<Student> foundStudent = repository.findStudentById(1L);

        assertTrue(foundStudent.isPresent());
        assertSame(kasun, foundStudent.orElseThrow());
    }

    @Test
    void returnsEmptyOptionalForUnknownId() {
        // An ID that has not been saved has no matching student
        InMemoryStudentRepository repository = new InMemoryStudentRepository();

        assertEquals(Optional.empty(), repository.findStudentById(99L));
    }

    @Test
    void deletesStudentById() {
        // Deleting an ID removes that student from the repository
        InMemoryStudentRepository repository = new InMemoryStudentRepository();
        Student kasun = new Student(1L, "Kasun", "Perera", "kasun@example.lk");
        repository.saveStudent(kasun);

        repository.deleteStudentById(1L);

        assertFalse(repository.studentExistsById(1L));
    }

    @Test
    void confirmsIdExistsAfterSavingStudent() {
        // The repository reports true for an ID after its student is saved
        InMemoryStudentRepository repository = new InMemoryStudentRepository();
        repository.saveStudent(new Student(1L, "Kasun", "Perera", "kasun@example.lk"));

        assertTrue(repository.studentExistsById(1L));
    }

    @Test
    void confirmsUnknownIdDoesNotExist() {
        // The repository reports false for an ID that has not been saved
        InMemoryStudentRepository repository = new InMemoryStudentRepository();

        assertFalse(repository.studentExistsById(99L));
    }

    @Test
    void storesTwoStudentsWithDifferentIds() {
        // Students with different IDs remain separately available
        InMemoryStudentRepository repository = new InMemoryStudentRepository();
        Student kasun = new Student(1L, "Kasun", "Perera", "kasun@example.lk");
        Student nethmi = new Student(2L, "Nethmi", "Fernando", "nethmi@example.lk");
        repository.saveStudent(kasun);
        repository.saveStudent(nethmi);

        assertSame(kasun, repository.findStudentById(1L).orElseThrow());
        assertSame(nethmi, repository.findStudentById(2L).orElseThrow());
    }

    @Test
    void savingStudentWithDuplicateIdReplacesPreviousStudent() {
        // Saving a second student with the same ID replaces the first one
        InMemoryStudentRepository repository = new InMemoryStudentRepository();
        Student firstStudent = new Student(1L, "Kasun", "Perera", "kasun@example.lk");
        Student replacement = new Student(1L, "Nethmi", "Fernando", "nethmi@example.lk");
        repository.saveStudent(firstStudent);

        repository.saveStudent(replacement);

        assertSame(replacement, repository.findStudentById(1L).orElseThrow());
        assertEquals(1, repository.getAllStudents().size());
    }

    @Test
    void clearingReturnedListDoesNotRemoveSavedStudents() {
        // Clearing the returned list does not clear the repository
        InMemoryStudentRepository repository = new InMemoryStudentRepository();
        Student kasun = new Student(1L, "Kasun", "Perera", "kasun@example.lk");
        Student nethmi = new Student(2L, "Nethmi", "Fernando", "nethmi@example.lk");
        repository.saveStudent(kasun);
        repository.saveStudent(nethmi);
        List<Student> students = repository.getAllStudents();

        students.clear();

        assertSame(kasun, repository.findStudentById(1L).orElseThrow());
        assertSame(nethmi, repository.findStudentById(2L).orElseThrow());
    }

    @Test
    void deletingMissingIdDoesNotRemoveSavedStudent() {
        // Deleting an ID that is not present leaves other students untouched
        InMemoryStudentRepository repository = new InMemoryStudentRepository();
        Student kasun = new Student(1L, "Kasun", "Perera", "kasun@example.lk");
        repository.saveStudent(kasun);

        repository.deleteStudentById(99L);

        assertSame(kasun, repository.findStudentById(1L).orElseThrow());
    }
}
