package com.kavithpalansuriya.course_enrolment_system.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.kavithpalansuriya.course_enrolment_system.exception.ConflictException;
import com.kavithpalansuriya.course_enrolment_system.exception.NotFoundException;
import com.kavithpalansuriya.course_enrolment_system.model.Student;
import com.kavithpalansuriya.course_enrolment_system.repository.StudentRepository;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private StudentRepository studentRepository;

    @InjectMocks
    private StudentService studentService;

    @Test
    void saveStudentDelegatesToRepositoryAndReturnsSavedStudent() {
        // The service returns the student saved by the repository
        Student student = new Student(1L, "Nethmi", "Fernando", "nethmi.fernando@example.lk");
        when(studentRepository.saveStudent(student)).thenReturn(student);

        Student savedStudent = studentService.saveStudent(student);

        assertSame(student, savedStudent);
        verify(studentRepository).saveStudent(student);
    }

    @Test
    void createsStudentWhenIdDoesNotExist() {
        Student student = new Student(1L, "Nethmi", "Fernando", "nethmi.fernando@example.lk");
        when(studentRepository.studentExistsById(1L)).thenReturn(false);
        when(studentRepository.saveStudent(student)).thenReturn(student);

        assertSame(student, studentService.createStudent(student));

        verify(studentRepository).studentExistsById(1L);
        verify(studentRepository).saveStudent(student);
    }

    @Test
    void rejectsCreatingStudentWithExistingId() {
        Student student = new Student(1L, "Nethmi", "Fernando", "nethmi.fernando@example.lk");
        when(studentRepository.studentExistsById(1L)).thenReturn(true);

        ConflictException exception = assertThrows(
                ConflictException.class, () -> studentService.createStudent(student));

        assertEquals("A student with ID 1 already exists.", exception.getMessage());
        verify(studentRepository, never()).saveStudent(student);
    }

    @Test
    void updatesExistingStudent() {
        Student student = new Student(1L, "Nethmi", "Fernando", "nethmi.updated@example.lk");
        when(studentRepository.studentExistsById(1L)).thenReturn(true);
        when(studentRepository.saveStudent(student)).thenReturn(student);

        assertSame(student, studentService.updateStudent(1L, student));

        verify(studentRepository).studentExistsById(1L);
        verify(studentRepository).saveStudent(student);
    }

    @Test
    void rejectsUpdatingMissingStudent() {
        Student student = new Student(99L, "Nethmi", "Fernando", "nethmi@example.lk");
        when(studentRepository.studentExistsById(99L)).thenReturn(false);

        NotFoundException exception = assertThrows(
                NotFoundException.class, () -> studentService.updateStudent(99L, student));

        assertEquals("Student with ID 99 was not found.", exception.getMessage());
        verify(studentRepository, never()).saveStudent(student);
    }

    @Test
    void getAllStudentsReturnsRepositoryList() {
        // The service returns the list supplied by the repository
        List<Student> students = List.of(
                new Student(1L, "Nethmi", "Fernando", "nethmi.fernando@example.lk"),
                new Student(2L, "Kasun", "Perera", "kasun.perera@example.lk"));
        when(studentRepository.getAllStudents()).thenReturn(students);

        assertSame(students, studentService.getAllStudents());
        verify(studentRepository).getAllStudents();
    }

    @Test
    void searchesStudentsByFirstName() {
        Student kasun = new Student(1L, "Kasun", "Perera", "kasun.perera@example.com");
        when(studentRepository.getAllStudents()).thenReturn(List.of(
                kasun,
                new Student(2L, "Nethmi", "Fernando", "nethmi.fernando@example.com")));

        List<Student> results = studentService.searchStudentsByName("Kasun");

        assertEquals(1, results.size());
        assertSame(kasun, results.get(0));
    }

    @Test
    void searchesStudentsByLastName() {
        Student kasun = new Student(1L, "Kasun", "Perera", "kasun.perera@example.com");
        when(studentRepository.getAllStudents()).thenReturn(List.of(
                kasun,
                new Student(2L, "Nethmi", "Fernando", "nethmi.fernando@example.com")));

        List<Student> results = studentService.searchStudentsByName("Perera");

        assertEquals(1, results.size());
        assertSame(kasun, results.get(0));
    }

    @Test
    void searchesStudentNamesWithoutCaseSensitivity() {
        Student kasun = new Student(1L, "Kasun", "Perera", "kasun.perera@example.com");
        when(studentRepository.getAllStudents()).thenReturn(List.of(kasun));

        List<Student> results = studentService.searchStudentsByName("kAsUn");

        assertEquals(1, results.size());
        assertSame(kasun, results.get(0));
    }

    @Test
    void returnsEmptyListWhenNoStudentNameMatches() {
        when(studentRepository.getAllStudents()).thenReturn(List.of(
                new Student(1L, "Kasun", "Perera", "kasun.perera@example.com")));

        assertTrue(studentService.searchStudentsByName("Amara").isEmpty());
    }

    @Test
    void rejectsMissingOrBlankStudentSearchName() {
        assertThrows(IllegalArgumentException.class, () -> studentService.searchStudentsByName(null));
        assertThrows(IllegalArgumentException.class, () -> studentService.searchStudentsByName("  "));
    }

    @Test
    void returnsTotalNumberOfStudents() {
        when(studentRepository.getAllStudents()).thenReturn(List.of(
                new Student(1L, "Kasun", "Perera", "kasun.perera@example.com"),
                new Student(2L, "Nethmi", "Fernando", "nethmi.fernando@example.com")));

        assertEquals(2L, studentService.getTotalStudentCount());
        verify(studentRepository).getAllStudents();
    }

    @Test
    void findStudentByIdReturnsFoundStudent() {
        // The service returns the student found by the repository
        Student student = new Student(1L, "Nethmi", "Fernando", "nethmi.fernando@example.lk");
        when(studentRepository.findStudentById(1L)).thenReturn(Optional.of(student));

        assertSame(student, studentService.findStudentById(1L).orElseThrow());
        verify(studentRepository).findStudentById(1L);
    }

    @Test
    void findStudentByIdReturnsEmptyWhenStudentIsNotFound() {
        // The service returns an empty Optional when the repository finds no student
        when(studentRepository.findStudentById(99L)).thenReturn(Optional.empty());

        assertTrue(studentService.findStudentById(99L).isEmpty());
        verify(studentRepository).findStudentById(99L);
    }

    @Test
    void deleteStudentByIdDelegatesCorrectIdToRepository() {
        // The service asks the repository to delete the requested ID
        when(studentRepository.studentExistsById(1L)).thenReturn(true);

        studentService.deleteStudentById(1L);

        verify(studentRepository).studentExistsById(1L);
        verify(studentRepository).deleteStudentById(1L);
    }

    @Test
    void rejectsDeletingMissingStudent() {
        when(studentRepository.studentExistsById(99L)).thenReturn(false);

        NotFoundException exception = assertThrows(
                NotFoundException.class, () -> studentService.deleteStudentById(99L));

        assertEquals("Student with ID 99 was not found.", exception.getMessage());
        verify(studentRepository, never()).deleteStudentById(99L);
    }

    @Test
    void studentExistsByIdReturnsTrueWhenRepositoryReportsTrue() {
        // The service returns true when the repository confirms the ID exists
        when(studentRepository.studentExistsById(1L)).thenReturn(true);

        assertTrue(studentService.studentExistsById(1L));
        verify(studentRepository).studentExistsById(1L);
    }

    @Test
    void studentExistsByIdReturnsFalseWhenRepositoryReportsFalse() {
        // The service returns false when the repository does not find the ID
        when(studentRepository.studentExistsById(99L)).thenReturn(false);

        assertFalse(studentService.studentExistsById(99L));
        verify(studentRepository).studentExistsById(99L);
    }
}
