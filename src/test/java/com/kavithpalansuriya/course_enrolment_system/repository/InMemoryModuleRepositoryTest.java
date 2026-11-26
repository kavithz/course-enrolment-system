package com.kavithpalansuriya.course_enrolment_system.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.kavithpalansuriya.course_enrolment_system.model.Module;

class InMemoryModuleRepositoryTest {

    @Test
    void savesModuleAndFindsItById() {
        // Saving returns the same module and makes it available by ID
        InMemoryModuleRepository repository = new InMemoryModuleRepository();
        Module programming = new Module(1L, "ICT101", "Programming", 120, 3);

        assertSame(programming, repository.saveModule(programming));
        Module foundModule = repository.findModuleById(1L).orElseThrow();
        assertSame(programming, foundModule);
        assertEquals(1L, foundModule.getModuleId());
        assertEquals("ICT101", foundModule.getModuleCode());
    }

    @Test
    void retrievesAllSavedModules() {
        // The list contains every module saved in this repository
        InMemoryModuleRepository repository = new InMemoryModuleRepository();
        Module programming = new Module(1L, "ICT101", "Programming", 120, 3);
        Module mathematics = new Module(2L, "MAT201", "Mathematics", 80, 4);
        repository.saveModule(programming);
        repository.saveModule(mathematics);

        List<Module> modules = repository.getAllModules();

        assertEquals(2, modules.size());
        assertTrue(modules.contains(programming));
        assertTrue(modules.contains(mathematics));
    }

    @Test
    void findsModuleWithExistingId() {
        // The returned Optional contains the module stored with that ID
        InMemoryModuleRepository repository = new InMemoryModuleRepository();
        Module programming = new Module(1L, "ICT101", "Programming", 120, 3);
        repository.saveModule(programming);

        Optional<Module> foundModule = repository.findModuleById(1L);

        assertTrue(foundModule.isPresent());
        assertSame(programming, foundModule.orElseThrow());
    }

    @Test
    void returnsEmptyOptionalForUnknownId() {
        // An ID that has not been saved has no matching module
        InMemoryModuleRepository repository = new InMemoryModuleRepository();

        assertEquals(Optional.empty(), repository.findModuleById(99L));
    }

    @Test
    void deletesModuleById() {
        // Deleting an ID removes that module from the repository
        InMemoryModuleRepository repository = new InMemoryModuleRepository();
        Module programming = new Module(1L, "ICT101", "Programming", 120, 3);
        repository.saveModule(programming);

        repository.deleteModuleById(1L);

        assertFalse(repository.moduleExistsById(1L));
        assertTrue(repository.getAllModules().isEmpty());
    }

    @Test
    void confirmsIdExistsAfterSavingModule() {
        // The repository reports true for an ID after its module is saved
        InMemoryModuleRepository repository = new InMemoryModuleRepository();
        repository.saveModule(new Module(1L, "ICT101", "Programming", 120, 3));

        assertTrue(repository.moduleExistsById(1L));
    }

    @Test
    void confirmsUnknownIdDoesNotExist() {
        // The repository reports false for an ID that has not been saved
        InMemoryModuleRepository repository = new InMemoryModuleRepository();

        assertFalse(repository.moduleExistsById(99L));
    }

    @Test
    void storesTwoModulesWithDifferentIds() {
        // Modules with different IDs remain separately available
        InMemoryModuleRepository repository = new InMemoryModuleRepository();
        Module programming = new Module(1L, "ICT101", "Programming", 120, 3);
        Module mathematics = new Module(2L, "MAT201", "Mathematics", 80, 4);
        repository.saveModule(programming);
        repository.saveModule(mathematics);

        assertSame(programming, repository.findModuleById(1L).orElseThrow());
        assertSame(mathematics, repository.findModuleById(2L).orElseThrow());
    }

    @Test
    void savingModuleWithDuplicateIdReplacesPreviousModule() {
        // Saving a second module with the same ID replaces the first one
        InMemoryModuleRepository repository = new InMemoryModuleRepository();
        Module firstModule = new Module(1L, "ICT101", "Programming", 120, 3);
        Module replacement = new Module(1L, "ICT102", "Data Structures", 100, 4);
        repository.saveModule(firstModule);

        repository.saveModule(replacement);

        assertSame(replacement, repository.findModuleById(1L).orElseThrow());
        assertEquals(1, repository.getAllModules().size());
    }

    @Test
    void clearingReturnedListDoesNotRemoveSavedModules() {
        // Clearing the returned list does not clear the repository
        InMemoryModuleRepository repository = new InMemoryModuleRepository();
        Module programming = new Module(1L, "ICT101", "Programming", 120, 3);
        Module mathematics = new Module(2L, "MAT201", "Mathematics", 80, 4);
        repository.saveModule(programming);
        repository.saveModule(mathematics);
        List<Module> modules = repository.getAllModules();

        modules.clear();

        assertSame(programming, repository.findModuleById(1L).orElseThrow());
        assertSame(mathematics, repository.findModuleById(2L).orElseThrow());
    }

    @Test
    void deletingMissingIdDoesNotRemoveSavedModules() {
        // Deleting an ID that is not present leaves other modules untouched
        InMemoryModuleRepository repository = new InMemoryModuleRepository();
        Module programming = new Module(1L, "ICT101", "Programming", 120, 3);
        repository.saveModule(programming);

        repository.deleteModuleById(99L);

        assertSame(programming, repository.findModuleById(1L).orElseThrow());
    }
}
