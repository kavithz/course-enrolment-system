package com.kavithpalansuriya.course_enrolment_system.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.kavithpalansuriya.course_enrolment_system.exception.BadRequestException;
import com.kavithpalansuriya.course_enrolment_system.exception.ConflictException;
import com.kavithpalansuriya.course_enrolment_system.exception.NotFoundException;
import com.kavithpalansuriya.course_enrolment_system.model.Enrolment;
import com.kavithpalansuriya.course_enrolment_system.model.EnrolmentHistory;
import com.kavithpalansuriya.course_enrolment_system.model.Module;
import com.kavithpalansuriya.course_enrolment_system.model.Student;
import com.kavithpalansuriya.course_enrolment_system.repository.EnrolmentRepository;
import com.kavithpalansuriya.course_enrolment_system.repository.EnrolmentHistoryRepository;
import com.kavithpalansuriya.course_enrolment_system.repository.InMemoryEnrolmentHistoryRepository;
import com.kavithpalansuriya.course_enrolment_system.repository.InMemoryEnrolmentRepository;
import com.kavithpalansuriya.course_enrolment_system.repository.ModuleRepository;
import com.kavithpalansuriya.course_enrolment_system.repository.StudentRepository;
import com.kavithpalansuriya.course_enrolment_system.service.rule.FullModuleEnrolmentRule;

@ExtendWith(MockitoExtension.class)
class EnrolmentServiceTest {

    @Mock
    private EnrolmentRepository enrolmentRepository;

    @Mock
    private EnrolmentHistoryRepository enrolmentHistoryRepository;

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private ModuleRepository moduleRepository;

    @Mock
    private FullModuleEnrolmentRule fullModuleEnrolmentRule;

    @InjectMocks
    private EnrolmentService enrolmentService;

    @Test
    void enrolsStudentWhenModuleHasCapacity() {
        Student student = createStudent(101L);
        Module module = createModule(201L, 2);
        stubEnrolmentInputs(student, module, List.of());
        stubSaveEnrolment();

        Enrolment saved = enrolmentService.enrolStudent(101L, 201L);

        assertEquals(Enrolment.Status.ENROLLED, saved.getStatus());
        verify(enrolmentRepository).saveEnrolment(saved);
        verifyNoInteractions(fullModuleEnrolmentRule);
    }

    @Test
    void savesEnrolmentWithStudentModuleIdDateAndEnrolledStatus() {
        Student student = createStudent(101L);
        Module module = createModule(201L, 2);
        LocalDate expectedDate = LocalDate.now();
        stubEnrolmentInputs(student, module, List.of());
        stubSaveEnrolment();
        ArgumentCaptor<Enrolment> savedEnrolment = ArgumentCaptor.forClass(Enrolment.class);

        Enrolment result = enrolmentService.enrolStudent(101L, 201L);

        verify(enrolmentRepository).saveEnrolment(savedEnrolment.capture());
        Enrolment saved = savedEnrolment.getValue();
        assertSame(student, saved.getStudent());
        assertSame(module, saved.getModule());
        assertEquals(1L, saved.getEnrolmentId());
        assertEquals(expectedDate, saved.getEnrolmentDate());
        assertEquals(Enrolment.Status.ENROLLED, saved.getStatus());
        assertSame(saved, result);
    }

    @Test
    void recordsCreatedHistoryAfterSuccessfullySavingEnrolment() {
        Student student = createStudent(101L);
        Module module = createModule(201L, 2);
        stubEnrolmentInputs(student, module, List.of());
        stubSaveEnrolment();
        ArgumentCaptor<EnrolmentHistory> savedHistory = ArgumentCaptor.forClass(EnrolmentHistory.class);
        LocalDateTime beforeEnrolment = LocalDateTime.now();

        Enrolment saved = enrolmentService.enrolStudent(101L, 201L);

        LocalDateTime afterEnrolment = LocalDateTime.now();
        InOrder saveOrder = inOrder(enrolmentRepository, enrolmentHistoryRepository);
        saveOrder.verify(enrolmentRepository).saveEnrolment(saved);
        saveOrder.verify(enrolmentHistoryRepository).getAllHistory();
        saveOrder.verify(enrolmentHistoryRepository, times(1)).saveHistory(savedHistory.capture());

        EnrolmentHistory history = savedHistory.getValue();
        assertEquals(1L, history.getHistoryId());
        assertEquals(saved.getEnrolmentId(), history.getEnrolmentId());
        assertEquals(101L, history.getStudentId());
        assertEquals(201L, history.getModuleId());
        assertEquals("ICT101", history.getModuleCode());
        assertEquals("Programming", history.getModuleName());
        assertEquals(EnrolmentHistory.EventType.CREATED, history.getEventType());
        assertEquals(Enrolment.Status.ENROLLED, history.getEnrolmentStatus());
        assertFalse(history.getEventTimestamp().isBefore(beforeEnrolment));
        assertFalse(history.getEventTimestamp().isAfter(afterEnrolment));
    }

    @Test
    void rejectsNullStudentIdWithoutSaving() {
        BadRequestException exception = assertThrows(
                BadRequestException.class, () -> enrolmentService.enrolStudent(null, 201L));

        assertEquals("Student ID must not be null.", exception.getMessage());
        verifyNoInteractions(
                studentRepository, moduleRepository, enrolmentRepository,
                enrolmentHistoryRepository, fullModuleEnrolmentRule);
    }

    @Test
    void rejectsNullModuleIdWithoutSaving() {
        BadRequestException exception = assertThrows(
                BadRequestException.class, () -> enrolmentService.enrolStudent(101L, null));

        assertEquals("Module ID must not be null.", exception.getMessage());
        verifyNoInteractions(
                studentRepository, moduleRepository, enrolmentRepository,
                enrolmentHistoryRepository, fullModuleEnrolmentRule);
    }

    @Test
    void rejectsMissingStudentWithoutSaving() {
        when(studentRepository.findStudentById(101L)).thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(
                NotFoundException.class, () -> enrolmentService.enrolStudent(101L, 201L));

        assertEquals("Student with ID 101 was not found.", exception.getMessage());
        verify(enrolmentRepository, never()).saveEnrolment(any(Enrolment.class));
        verifyNoInteractions(enrolmentHistoryRepository);
        verifyNoInteractions(moduleRepository);
    }

    @Test
    void rejectsMissingModuleWithoutSaving() {
        when(studentRepository.findStudentById(101L)).thenReturn(Optional.of(createStudent(101L)));
        when(moduleRepository.findModuleById(201L)).thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(
                NotFoundException.class, () -> enrolmentService.enrolStudent(101L, 201L));

        assertEquals("Module with ID 201 was not found.", exception.getMessage());
        verify(enrolmentRepository, never()).saveEnrolment(any(Enrolment.class));
        verifyNoInteractions(enrolmentHistoryRepository);
    }

    @Test
    void rejectsDuplicateEnrolledStudentAndModuleWithoutSaving() {
        Student student = createStudent(101L);
        Module module = createModule(201L, 2);
        Enrolment existing = createExistingEnrolment(1L, 101L, 201L, Enrolment.Status.ENROLLED);
        stubEnrolmentInputs(student, module, List.of(existing));

        ConflictException exception = assertThrows(
                ConflictException.class, () -> enrolmentService.enrolStudent(101L, 201L));

        assertEquals("Student with ID 101 is already enrolled in module with ID 201.", exception.getMessage());
        verify(enrolmentRepository, never()).saveEnrolment(any(Enrolment.class));
        verifyNoInteractions(enrolmentHistoryRepository);
    }

    @Test
    void rejectsDuplicateWaitingStudentAndModuleWithoutSaving() {
        Student student = createStudent(101L);
        Module module = createModule(201L, 2);
        Enrolment existing = createExistingEnrolment(1L, 101L, 201L, Enrolment.Status.WAITING);
        stubEnrolmentInputs(student, module, List.of(existing));

        ConflictException exception = assertThrows(
                ConflictException.class, () -> enrolmentService.enrolStudent(101L, 201L));

        assertEquals("Student with ID 101 is already enrolled in module with ID 201.", exception.getMessage());
        verify(enrolmentRepository, never()).saveEnrolment(any(Enrolment.class));
        verifyNoInteractions(enrolmentHistoryRepository);
    }

    @Test
    void usesWaitingRuleAndSavesWaitingEnrolmentWhenModuleIsFull() {
        Student student = createStudent(101L);
        Module module = createModule(201L, 1);
        Enrolment existing = createExistingEnrolment(1L, 102L, 201L, Enrolment.Status.ENROLLED);
        stubEnrolmentInputs(student, module, List.of(existing));
        stubSaveEnrolment();
        when(fullModuleEnrolmentRule.getStatusWhenFull()).thenReturn(Enrolment.Status.WAITING);

        Enrolment saved = enrolmentService.enrolStudent(101L, 201L);

        assertEquals(Enrolment.Status.WAITING, saved.getStatus());
        verify(fullModuleEnrolmentRule).getStatusWhenFull();
        verify(enrolmentRepository).saveEnrolment(saved);
    }

    @Test
    void existingWaitingEnrolmentsDoNotCountTowardCapacity() {
        Student student = createStudent(101L);
        Module module = createModule(201L, 1);
        Enrolment waiting = createExistingEnrolment(1L, 102L, 201L, Enrolment.Status.WAITING);
        stubEnrolmentInputs(student, module, List.of(waiting));
        stubSaveEnrolment();

        Enrolment saved = enrolmentService.enrolStudent(101L, 201L);

        assertEquals(Enrolment.Status.ENROLLED, saved.getStatus());
        verifyNoInteractions(fullModuleEnrolmentRule);
    }

    @Test
    void enrolmentsForOtherModulesDoNotCountTowardCapacity() {
        Student student = createStudent(101L);
        Module module = createModule(201L, 1);
        Enrolment otherModuleEnrolment = createExistingEnrolment(
                1L, 102L, 202L, Enrolment.Status.ENROLLED);
        stubEnrolmentInputs(student, module, List.of(otherModuleEnrolment));
        stubSaveEnrolment();

        Enrolment saved = enrolmentService.enrolStudent(101L, 201L);

        assertEquals(Enrolment.Status.ENROLLED, saved.getStatus());
        verifyNoInteractions(fullModuleEnrolmentRule);
    }

    @Test
    void doesNotSaveWhenFullModuleRuleRejectsEnrolment() {
        Student student = createStudent(101L);
        Module module = createModule(201L, 1);
        Enrolment existing = createExistingEnrolment(1L, 102L, 201L, Enrolment.Status.ENROLLED);
        stubEnrolmentInputs(student, module, List.of(existing));
        when(fullModuleEnrolmentRule.getStatusWhenFull())
                .thenThrow(new ConflictException("Cannot enrol student because the module is full."));

        ConflictException exception = assertThrows(
                ConflictException.class, () -> enrolmentService.enrolStudent(101L, 201L));

        assertEquals("Cannot enrol student because the module is full.", exception.getMessage());
        verify(fullModuleEnrolmentRule).getStatusWhenFull();
        verify(enrolmentRepository, never()).saveEnrolment(any(Enrolment.class));
        verifyNoInteractions(enrolmentHistoryRepository);
    }

    @Test
    void firstEnrolmentReceivesIdOne() {
        Student student = createStudent(101L);
        Module module = createModule(201L, 1);
        stubEnrolmentInputs(student, module, List.of());
        stubSaveEnrolment();

        Enrolment saved = enrolmentService.enrolStudent(101L, 201L);

        assertEquals(1L, saved.getEnrolmentId());
    }

    @Test
    void nextEnrolmentIdIsOneGreaterThanTheHighestExistingId() {
        Student student = createStudent(101L);
        Module module = createModule(201L, 1);
        List<Enrolment> existing = List.of(
                createExistingEnrolment(8L, 102L, 202L, Enrolment.Status.ENROLLED),
                createExistingEnrolment(23L, 103L, 203L, Enrolment.Status.WAITING));
        stubEnrolmentInputs(student, module, existing);
        stubSaveEnrolment();

        Enrolment saved = enrolmentService.enrolStudent(101L, 201L);

        assertEquals(24L, saved.getEnrolmentId());
    }

    @Test
    void rejectsIdGenerationWhenHighestExistingIdCannotBeIncremented() {
        Student student = createStudent(101L);
        Module module = createModule(201L, 1);
        Enrolment existing = createExistingEnrolment(
                Long.MAX_VALUE, 102L, 202L, Enrolment.Status.ENROLLED);
        stubEnrolmentInputs(student, module, List.of(existing));
        when(enrolmentHistoryRepository.getAllHistory()).thenReturn(List.of());

        assertThrows(IllegalStateException.class, () -> enrolmentService.enrolStudent(101L, 201L));

        verify(enrolmentRepository, never()).saveEnrolment(any(Enrolment.class));
        verify(enrolmentHistoryRepository).getAllHistory();
        verify(enrolmentHistoryRepository, never()).saveHistory(any(EnrolmentHistory.class));
    }

    @Test
    void doesNotReuseEnrolmentIdAfterDeletingAnEnrolment() {
        InMemoryEnrolmentRepository enrolmentRepository = new InMemoryEnrolmentRepository();
        InMemoryEnrolmentHistoryRepository historyRepository = new InMemoryEnrolmentHistoryRepository();
        Student student = createStudent(101L);
        Module module = createModule(201L, 2);
        when(studentRepository.findStudentById(101L)).thenReturn(Optional.of(student));
        when(moduleRepository.findModuleById(201L)).thenReturn(Optional.of(module));
        EnrolmentService service = new EnrolmentService(
                enrolmentRepository, historyRepository, studentRepository, moduleRepository, fullModuleEnrolmentRule);

        Enrolment first = service.enrolStudent(101L, 201L);
        service.deleteEnrolmentById(first.getEnrolmentId());
        Enrolment second = service.enrolStudent(101L, 201L);

        assertTrue(second.getEnrolmentId() > first.getEnrolmentId());
        assertEquals(2L, second.getEnrolmentId());
    }

    @Test
    void rejectsIdGenerationWhenHighestHistoricalIdCannotBeIncremented() {
        Student student = createStudent(101L);
        Module module = createModule(201L, 1);
        stubEnrolmentInputs(student, module, List.of());
        when(enrolmentHistoryRepository.getAllHistory()).thenReturn(List.of(new EnrolmentHistory(
                1L, Long.MAX_VALUE, 102L, 202L, "ICT202", "Programming",
                EnrolmentHistory.EventType.DELETED, Enrolment.Status.ENROLLED,
                LocalDateTime.now())));

        assertThrows(IllegalStateException.class, () -> enrolmentService.enrolStudent(101L, 201L));

        verify(enrolmentRepository, never()).saveEnrolment(any(Enrolment.class));
        verify(enrolmentHistoryRepository).getAllHistory();
        verify(enrolmentHistoryRepository, never()).saveHistory(any(EnrolmentHistory.class));
    }

    private void verifyBasicDependenciesWereNotUsed() {
        verifyNoInteractions(studentRepository, moduleRepository, enrolmentHistoryRepository, fullModuleEnrolmentRule);
    }

    @Test
    void saveEnrolmentDelegatesToRepositoryAndReturnsSavedEnrolment() {
        // The service returns the enrolment saved by its repository
        Enrolment enrolment = createEnrolment(
                1L, 101L, "Kasun", "Perera", 201L, "ICT101", "Programming");
        when(enrolmentRepository.saveEnrolment(enrolment)).thenReturn(enrolment);

        Enrolment savedEnrolment = enrolmentService.saveEnrolment(enrolment);

        assertSame(enrolment, savedEnrolment);
        verify(enrolmentRepository).saveEnrolment(enrolment);
        verifyBasicDependenciesWereNotUsed();
    }

    @Test
    void getAllEnrolmentsReturnsRepositoryList() {
        // The service returns the list supplied by its repository
        List<Enrolment> enrolments = List.of(
                createEnrolment(1L, 101L, "Kasun", "Perera", 201L, "ICT101", "Programming"),
                createEnrolment(2L, 102L, "Nethmi", "Fernando", 202L, "MAT201", "Mathematics"));
        when(enrolmentRepository.getAllEnrolments()).thenReturn(enrolments);

        assertSame(enrolments, enrolmentService.getAllEnrolments());
        verify(enrolmentRepository).getAllEnrolments();
        verifyBasicDependenciesWereNotUsed();
    }

    @Test
    void returnsHistoryForExistingStudent() {
        Student student = createStudent(101L);
        List<EnrolmentHistory> history = List.of(new EnrolmentHistory(
                1L, 10L, 101L, 201L, "ICT101", "Programming",
                EnrolmentHistory.EventType.CREATED, Enrolment.Status.ENROLLED,
                LocalDateTime.of(2026, 1, 15, 9, 30)));
        when(studentRepository.findStudentById(101L)).thenReturn(Optional.of(student));
        when(enrolmentHistoryRepository.getHistoryByStudentId(101L)).thenReturn(history);

        assertSame(history, enrolmentService.getEnrolmentHistoryByStudentId(101L));

        verify(studentRepository).findStudentById(101L);
        verify(enrolmentHistoryRepository).getHistoryByStudentId(101L);
    }

    @Test
    void throwsWhenHistoryIsRequestedForUnknownStudent() {
        when(studentRepository.findStudentById(99L)).thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(
                NotFoundException.class, () -> enrolmentService.getEnrolmentHistoryByStudentId(99L));

        assertEquals("Student with ID 99 was not found.", exception.getMessage());
        verifyNoInteractions(enrolmentHistoryRepository);
    }

    @Test
    void throwsNotFoundWhenEnrolmentsAreRequestedForUnknownStudent() {
        when(studentRepository.findStudentById(99L)).thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(
                NotFoundException.class, () -> enrolmentService.getEnrolmentsByStudentId(99L));

        assertEquals("Student with ID 99 was not found.", exception.getMessage());
        verifyNoInteractions(enrolmentRepository);
    }

    @Test
    void findEnrolmentByIdReturnsFoundEnrolment() {
        // The service returns the enrolment found by its repository
        Enrolment enrolment = createEnrolment(
                1L, 101L, "Kasun", "Perera", 201L, "ICT101", "Programming");
        when(enrolmentRepository.findEnrolmentById(1L)).thenReturn(Optional.of(enrolment));

        assertSame(enrolment, enrolmentService.findEnrolmentById(1L).orElseThrow());
        verify(enrolmentRepository).findEnrolmentById(1L);
        verifyBasicDependenciesWereNotUsed();
    }

    @Test
    void findEnrolmentByIdReturnsEmptyWhenEnrolmentIsNotFound() {
        // The service returns an empty Optional when no enrolment is found
        when(enrolmentRepository.findEnrolmentById(99L)).thenReturn(Optional.empty());

        assertTrue(enrolmentService.findEnrolmentById(99L).isEmpty());
        verify(enrolmentRepository).findEnrolmentById(99L);
        verifyBasicDependenciesWereNotUsed();
    }

    @Test
    void throwsNotFoundAndSkipsHistoryAndRepositoryDeletionWhenEnrolmentIsMissing() {
        when(enrolmentRepository.findEnrolmentById(1L)).thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(
                NotFoundException.class, () -> enrolmentService.deleteEnrolmentById(1L));

        assertEquals("Enrolment with ID 1 was not found.", exception.getMessage());
        verify(enrolmentRepository).findEnrolmentById(1L);
        verify(enrolmentRepository, never()).deleteEnrolmentById(1L);
        verifyNoInteractions(enrolmentHistoryRepository);
    }

    @Test
    void recordsDeletedHistoryBeforeDeletingExistingEnrolment() {
        Enrolment enrolment = createEnrolment(
                10L, 101L, "Kasun", "Perera", 201L, "ICT101", "Programming");
        when(enrolmentRepository.findEnrolmentById(10L)).thenReturn(Optional.of(enrolment));
        when(enrolmentHistoryRepository.getAllHistory()).thenReturn(List.of());
        when(enrolmentHistoryRepository.saveHistory(any(EnrolmentHistory.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        ArgumentCaptor<EnrolmentHistory> savedHistory = ArgumentCaptor.forClass(EnrolmentHistory.class);

        enrolmentService.deleteEnrolmentById(10L);

        InOrder deleteOrder = inOrder(enrolmentRepository, enrolmentHistoryRepository);
        deleteOrder.verify(enrolmentRepository).findEnrolmentById(10L);
        deleteOrder.verify(enrolmentHistoryRepository).getAllHistory();
        deleteOrder.verify(enrolmentHistoryRepository).saveHistory(savedHistory.capture());
        deleteOrder.verify(enrolmentRepository).deleteEnrolmentById(10L);

        EnrolmentHistory history = savedHistory.getValue();
        assertEquals(1L, history.getHistoryId());
        assertEquals(10L, history.getEnrolmentId());
        assertEquals(101L, history.getStudentId());
        assertEquals(201L, history.getModuleId());
        assertEquals("ICT101", history.getModuleCode());
        assertEquals("Programming", history.getModuleName());
        assertEquals(EnrolmentHistory.EventType.DELETED, history.getEventType());
        assertEquals(Enrolment.Status.ENROLLED, history.getEnrolmentStatus());
        assertNotNull(history.getEventTimestamp());
    }

    @Test
    void enrolmentExistsByIdReturnsTrueWhenRepositoryReportsTrue() {
        // The service returns true when its repository confirms the ID exists
        when(enrolmentRepository.enrolmentExistsById(1L)).thenReturn(true);

        assertTrue(enrolmentService.enrolmentExistsById(1L));
        verify(enrolmentRepository).enrolmentExistsById(1L);
        verifyBasicDependenciesWereNotUsed();
    }

    @Test
    void enrolmentExistsByIdReturnsFalseWhenRepositoryReportsFalse() {
        // The service returns false when its repository does not find the ID
        when(enrolmentRepository.enrolmentExistsById(99L)).thenReturn(false);

        assertFalse(enrolmentService.enrolmentExistsById(99L));
        verify(enrolmentRepository).enrolmentExistsById(99L);
        verifyBasicDependenciesWereNotUsed();
    }

    private void stubEnrolmentInputs(Student student, Module module, List<Enrolment> existingEnrolments) {
        when(studentRepository.findStudentById(student.getStudentId())).thenReturn(Optional.of(student));
        when(moduleRepository.findModuleById(module.getModuleId())).thenReturn(Optional.of(module));
        when(enrolmentRepository.getAllEnrolments()).thenReturn(existingEnrolments);
    }

    private void stubSaveEnrolment() {
        when(enrolmentRepository.saveEnrolment(any(Enrolment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(enrolmentHistoryRepository.getAllHistory()).thenReturn(List.of());
        when(enrolmentHistoryRepository.saveHistory(any(EnrolmentHistory.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    private Student createStudent(Long studentId) {
        return new Student(studentId, "Kasun", "Perera", "kasun.perera@example.lk");
    }

    private Module createModule(Long moduleId, int capacity) {
        return new Module(moduleId, "ICT101", "Programming", capacity, 3);
    }

    private Enrolment createExistingEnrolment(
            Long enrolmentId, Long studentId, Long moduleId, Enrolment.Status status) {
        return new Enrolment(
                enrolmentId,
                createStudent(studentId),
                createModule(moduleId, 1),
                LocalDate.of(2026, 1, 15),
                status);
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
