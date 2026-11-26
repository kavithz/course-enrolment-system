package com.kavithpalansuriya.course_enrolment_system.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.kavithpalansuriya.course_enrolment_system.model.Lecturer;
import com.kavithpalansuriya.course_enrolment_system.repository.LecturerRepository;

@ExtendWith(MockitoExtension.class)
class LecturerServiceTest {

    @Mock
    private LecturerRepository lecturerRepository;

    @InjectMocks
    private LecturerService lecturerService;

    @Test
    void saveLecturerDelegatesToRepositoryAndReturnsSavedLecturer() {
        // The service returns the lecturer saved by the repository
        Lecturer lecturer = new Lecturer(
                1L, "Sajani", "Wijesinghe", "sajani.wijesinghe@example.lk", "Computing");
        when(lecturerRepository.saveLecturer(lecturer)).thenReturn(lecturer);

        Lecturer savedLecturer = lecturerService.saveLecturer(lecturer);

        assertSame(lecturer, savedLecturer);
        verify(lecturerRepository).saveLecturer(lecturer);
    }

    @Test
    void getAllLecturersReturnsRepositoryList() {
        // The service returns the list supplied by the repository
        List<Lecturer> lecturers = List.of(
                new Lecturer(
                        1L, "Sajani", "Wijesinghe", "sajani.wijesinghe@example.lk", "Computing"),
                new Lecturer(
                        2L, "Dinuka", "Perera", "dinuka.perera@example.lk", "Mathematics"));
        when(lecturerRepository.getAllLecturers()).thenReturn(lecturers);

        assertSame(lecturers, lecturerService.getAllLecturers());
        verify(lecturerRepository).getAllLecturers();
    }

    @Test
    void searchesLecturersByFirstName() {
        Lecturer anushka = new Lecturer(
                1L, "Anushka", "Wijesinghe", "anushka.wijesinghe@gmail.com", "Computing");
        when(lecturerRepository.getAllLecturers()).thenReturn(List.of(
                anushka,
                new Lecturer(2L, "Nimali", "Silva", "nimali.silva@gmail.com", "Engineering")));

        List<Lecturer> results = lecturerService.searchLecturersByName("Anushka");

        assertEquals(1, results.size());
        assertSame(anushka, results.get(0));
    }

    @Test
    void searchesLecturersByLastName() {
        Lecturer anushka = new Lecturer(
                1L, "Anushka", "Wijesinghe", "anushka.wijesinghe@gmail.com", "Computing");
        when(lecturerRepository.getAllLecturers()).thenReturn(List.of(
                anushka,
                new Lecturer(2L, "Nimali", "Silva", "nimali.silva@gmail.com", "Engineering")));

        List<Lecturer> results = lecturerService.searchLecturersByName("Wijesinghe");

        assertEquals(1, results.size());
        assertSame(anushka, results.get(0));
    }

    @Test
    void searchesLecturersByDepartment() {
        Lecturer anushka = new Lecturer(
                1L, "Anushka", "Wijesinghe", "anushka.wijesinghe@gmail.com", "Computing");
        when(lecturerRepository.getAllLecturers()).thenReturn(List.of(
                anushka,
                new Lecturer(2L, "Nimali", "Silva", "nimali.silva@gmail.com", "Engineering")));

        List<Lecturer> results = lecturerService.searchLecturersByName("Computing");

        assertEquals(1, results.size());
        assertSame(anushka, results.get(0));
    }

    @Test
    void searchesLecturerFieldsWithoutCaseSensitivity() {
        Lecturer nimali = new Lecturer(
                2L, "Nimali", "Silva", "nimali.silva@gmail.com", "Engineering");
        when(lecturerRepository.getAllLecturers()).thenReturn(List.of(nimali));

        List<Lecturer> results = lecturerService.searchLecturersByName("eNgInEeRiNg");

        assertEquals(1, results.size());
        assertSame(nimali, results.get(0));
    }

    @Test
    void returnsEmptyListWhenNoLecturerFieldMatches() {
        when(lecturerRepository.getAllLecturers()).thenReturn(List.of(
                new Lecturer(1L, "Anushka", "Wijesinghe", "anushka.wijesinghe@gmail.com", "Computing")));

        assertTrue(lecturerService.searchLecturersByName("History").isEmpty());
    }

    @Test
    void rejectsMissingOrBlankLecturerSearchName() {
        assertThrows(IllegalArgumentException.class, () -> lecturerService.searchLecturersByName(null));
        assertThrows(IllegalArgumentException.class, () -> lecturerService.searchLecturersByName("  "));
    }

    @Test
    void returnsTotalNumberOfLecturers() {
        when(lecturerRepository.getAllLecturers()).thenReturn(List.of(
                new Lecturer(1L, "Anushka", "Wijesinghe", "anushka.wijesinghe@gmail.com", "Computing"),
                new Lecturer(2L, "Nimali", "Silva", "nimali.silva@gmail.com", "Engineering")));

        assertEquals(2L, lecturerService.getTotalLecturerCount());
        verify(lecturerRepository).getAllLecturers();
    }

    @Test
    void returnsZeroWhenThereAreNoLecturers() {
        when(lecturerRepository.getAllLecturers()).thenReturn(List.of());

        assertEquals(0L, lecturerService.getTotalLecturerCount());
    }

    @Test
    void findLecturerByIdReturnsFoundLecturer() {
        // The service returns the lecturer found by the repository
        Lecturer lecturer = new Lecturer(
                1L, "Sajani", "Wijesinghe", "sajani.wijesinghe@example.lk", "Computing");
        when(lecturerRepository.findLecturerById(1L)).thenReturn(Optional.of(lecturer));

        assertSame(lecturer, lecturerService.findLecturerById(1L).orElseThrow());
        verify(lecturerRepository).findLecturerById(1L);
    }

    @Test
    void findLecturerByIdReturnsEmptyWhenLecturerIsNotFound() {
        // The service returns an empty Optional when the repository finds no lecturer
        when(lecturerRepository.findLecturerById(99L)).thenReturn(Optional.empty());

        assertTrue(lecturerService.findLecturerById(99L).isEmpty());
        verify(lecturerRepository).findLecturerById(99L);
    }

    @Test
    void deleteLecturerByIdDelegatesCorrectIdToRepository() {
        // The service asks the repository to delete the requested ID
        lecturerService.deleteLecturerById(1L);

        verify(lecturerRepository).deleteLecturerById(1L);
    }

    @Test
    void lecturerExistsByIdReturnsTrueWhenRepositoryReportsTrue() {
        // The service returns true when the repository confirms the ID exists
        when(lecturerRepository.lecturerExistsById(1L)).thenReturn(true);

        assertTrue(lecturerService.lecturerExistsById(1L));
        verify(lecturerRepository).lecturerExistsById(1L);
    }

    @Test
    void lecturerExistsByIdReturnsFalseWhenRepositoryReportsFalse() {
        // The service returns false when the repository does not find the ID
        when(lecturerRepository.lecturerExistsById(99L)).thenReturn(false);

        assertFalse(lecturerService.lecturerExistsById(99L));
        verify(lecturerRepository).lecturerExistsById(99L);
    }
}
