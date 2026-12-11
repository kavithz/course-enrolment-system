package com.kavithpalansuriya.course_enrolment_system.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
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

import com.kavithpalansuriya.course_enrolment_system.exception.BadRequestException;
import com.kavithpalansuriya.course_enrolment_system.exception.ConflictException;
import com.kavithpalansuriya.course_enrolment_system.exception.NotFoundException;
import com.kavithpalansuriya.course_enrolment_system.model.Module;
import com.kavithpalansuriya.course_enrolment_system.repository.ModuleRepository;

@ExtendWith(MockitoExtension.class)
class ModuleServiceTest {

    @Mock
    private ModuleRepository moduleRepository;

    @InjectMocks
    private ModuleService moduleService;

    @Test
    void saveModuleDelegatesToRepositoryAndReturnsSavedModule() {
        // The service returns the module saved by the repository
        Module module = new Module(1L, "ICT101", "Programming Fundamentals", 120, 3);
        when(moduleRepository.saveModule(module)).thenReturn(module);

        Module savedModule = moduleService.saveModule(module);

        assertSame(module, savedModule);
        verify(moduleRepository).saveModule(module);
    }

    @Test
    void createsModuleWhenIdDoesNotExist() {
        Module module = new Module(1L, "ICT101", "Programming Fundamentals", 120, 3);
        when(moduleRepository.moduleExistsById(1L)).thenReturn(false);
        when(moduleRepository.saveModule(module)).thenReturn(module);

        assertSame(module, moduleService.createModule(module));

        verify(moduleRepository).moduleExistsById(1L);
        verify(moduleRepository).saveModule(module);
    }

    @Test
    void rejectsCreatingModuleWithExistingId() {
        Module module = new Module(1L, "ICT101", "Programming Fundamentals", 120, 3);
        when(moduleRepository.moduleExistsById(1L)).thenReturn(true);

        ConflictException exception = assertThrows(
                ConflictException.class, () -> moduleService.createModule(module));

        assertEquals("A module with ID 1 already exists.", exception.getMessage());
        verify(moduleRepository, never()).saveModule(module);
    }

    @Test
    void updatesExistingModuleWhenIdsMatch() {
        Module module = new Module(1L, "ICT101", "Programming Fundamentals", 120, 3);
        when(moduleRepository.moduleExistsById(1L)).thenReturn(true);
        when(moduleRepository.saveModule(module)).thenReturn(module);

        assertSame(module, moduleService.updateModule(1L, module));

        verify(moduleRepository).moduleExistsById(1L);
        verify(moduleRepository).saveModule(module);
    }

    @Test
    void rejectsUpdatingMissingModuleBeforeCheckingBodyId() {
        Module module = new Module(2L, "ICT101", "Programming Fundamentals", 120, 3);
        when(moduleRepository.moduleExistsById(1L)).thenReturn(false);

        NotFoundException exception = assertThrows(
                NotFoundException.class, () -> moduleService.updateModule(1L, module));

        assertEquals("Module with ID 1 was not found.", exception.getMessage());
        verify(moduleRepository, never()).saveModule(module);
    }

    @Test
    void rejectsUpdatingExistingModuleWhenIdsDoNotMatch() {
        Module module = new Module(2L, "ICT101", "Programming Fundamentals", 120, 3);
        when(moduleRepository.moduleExistsById(1L)).thenReturn(true);

        BadRequestException exception = assertThrows(
                BadRequestException.class, () -> moduleService.updateModule(1L, module));

        assertEquals("The module ID in the body must match the URL ID.", exception.getMessage());
        verify(moduleRepository, never()).saveModule(module);
    }

    @Test
    void getAllModulesReturnsRepositoryList() {
        // The service returns the list supplied by the repository
        List<Module> modules = List.of(
                new Module(1L, "ICT101", "Programming Fundamentals", 120, 3),
                new Module(2L, "MAT201", "Applied Mathematics", 80, 4));
        when(moduleRepository.getAllModules()).thenReturn(modules);

        assertSame(modules, moduleService.getAllModules());
        verify(moduleRepository).getAllModules();
    }

    @Test
    void searchesModulesByName() {
        Module programming = new Module(1L, "ICT101", "Programming Fundamentals", 120, 3);
        when(moduleRepository.getAllModules()).thenReturn(List.of(
                programming,
                new Module(2L, "MAT201", "Applied Mathematics", 80, 4)));

        List<Module> results = moduleService.searchModulesByName("Programming");

        assertEquals(1, results.size());
        assertSame(programming, results.get(0));
    }

    @Test
    void searchesModulesByCode() {
        Module programming = new Module(1L, "ICT101", "Programming Fundamentals", 120, 3);
        when(moduleRepository.getAllModules()).thenReturn(List.of(
                programming,
                new Module(2L, "MAT201", "Applied Mathematics", 80, 4)));

        List<Module> results = moduleService.searchModulesByName("ICT101");

        assertEquals(1, results.size());
        assertSame(programming, results.get(0));
    }

    @Test
    void searchesModuleNamesAndCodesWithoutCaseSensitivity() {
        Module programming = new Module(1L, "ICT101", "Programming Fundamentals", 120, 3);
        when(moduleRepository.getAllModules()).thenReturn(List.of(programming));

        List<Module> results = moduleService.searchModulesByName("iCt101");

        assertEquals(1, results.size());
        assertSame(programming, results.get(0));
    }

    @Test
    void returnsEmptyListWhenNoModuleNameOrCodeMatches() {
        when(moduleRepository.getAllModules()).thenReturn(List.of(
                new Module(1L, "ICT101", "Programming Fundamentals", 120, 3)));

        assertTrue(moduleService.searchModulesByName("History").isEmpty());
    }

    @Test
    void rejectsMissingOrBlankModuleSearchName() {
        assertThrows(IllegalArgumentException.class, () -> moduleService.searchModulesByName(null));
        assertThrows(IllegalArgumentException.class, () -> moduleService.searchModulesByName("  "));
    }

    @Test
    void returnsTotalNumberOfModules() {
        when(moduleRepository.getAllModules()).thenReturn(List.of(
                new Module(1L, "ICT101", "Programming Fundamentals", 120, 3),
                new Module(2L, "MAT201", "Applied Mathematics", 80, 4)));

        assertEquals(2L, moduleService.getTotalModuleCount());
        verify(moduleRepository).getAllModules();
    }

    @Test
    void returnsZeroWhenThereAreNoModules() {
        when(moduleRepository.getAllModules()).thenReturn(List.of());

        assertEquals(0L, moduleService.getTotalModuleCount());
    }

    @Test
    void findModuleByIdReturnsFoundModule() {
        // The service returns the module found by the repository
        Module module = new Module(1L, "ICT101", "Programming Fundamentals", 120, 3);
        when(moduleRepository.findModuleById(1L)).thenReturn(Optional.of(module));

        assertSame(module, moduleService.findModuleById(1L).orElseThrow());
        verify(moduleRepository).findModuleById(1L);
    }

    @Test
    void findModuleByIdReturnsEmptyWhenModuleIsNotFound() {
        // The service returns an empty Optional when the repository finds no module
        when(moduleRepository.findModuleById(99L)).thenReturn(Optional.empty());

        assertTrue(moduleService.findModuleById(99L).isEmpty());
        verify(moduleRepository).findModuleById(99L);
    }

    @Test
    void deleteModuleByIdDelegatesCorrectIdToRepository() {
        // The service asks the repository to delete the requested ID
        when(moduleRepository.moduleExistsById(1L)).thenReturn(true);

        moduleService.deleteModuleById(1L);

        verify(moduleRepository).moduleExistsById(1L);
        verify(moduleRepository).deleteModuleById(1L);
    }

    @Test
    void rejectsDeletingMissingModule() {
        when(moduleRepository.moduleExistsById(99L)).thenReturn(false);

        NotFoundException exception = assertThrows(
                NotFoundException.class, () -> moduleService.deleteModuleById(99L));

        assertEquals("Module with ID 99 was not found.", exception.getMessage());
        verify(moduleRepository, never()).deleteModuleById(99L);
    }

    @Test
    void moduleExistsByIdReturnsTrueWhenRepositoryReportsTrue() {
        // The service returns true when the repository confirms the ID exists
        when(moduleRepository.moduleExistsById(1L)).thenReturn(true);

        assertTrue(moduleService.moduleExistsById(1L));
        verify(moduleRepository).moduleExistsById(1L);
    }

    @Test
    void moduleExistsByIdReturnsFalseWhenRepositoryReportsFalse() {
        // The service returns false when the repository does not find the ID
        when(moduleRepository.moduleExistsById(99L)).thenReturn(false);

        assertFalse(moduleService.moduleExistsById(99L));
        verify(moduleRepository).moduleExistsById(99L);
    }
}
