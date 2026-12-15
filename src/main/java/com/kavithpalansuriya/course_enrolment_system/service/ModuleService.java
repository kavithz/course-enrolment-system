package com.kavithpalansuriya.course_enrolment_system.service;

import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.kavithpalansuriya.course_enrolment_system.exception.BadRequestException;
import com.kavithpalansuriya.course_enrolment_system.exception.ConflictException;
import com.kavithpalansuriya.course_enrolment_system.exception.NotFoundException;
import com.kavithpalansuriya.course_enrolment_system.model.Module;
import com.kavithpalansuriya.course_enrolment_system.repository.ModuleRepository;

// Applies module business rules and delegates storage to the repository
@Service
public class ModuleService {
    private final ModuleRepository moduleRepository;

    // Constructor injection keeps persistence separate from module business logic
    public ModuleService(ModuleRepository moduleRepository) {
        this.moduleRepository = moduleRepository;
    }

    // Check for duplicate IDs when creating a module. Updates must use the same ID in the path and body
    public Module saveModule(Module module) {
        return moduleRepository.saveModule(module);
    }

    public Module createModule(Module module) {
        if (moduleExistsById(module.getModuleId())) {
            throw new ConflictException(
                    "A module with ID " + module.getModuleId() + " already exists.");
        }

        return saveModule(module);
    }

    public Module updateModule(Long moduleId, Module module) {
        if (!moduleExistsById(moduleId)) {
            throw new NotFoundException("Module with ID " + moduleId + " was not found.");
        }
        if (!moduleId.equals(module.getModuleId())) {
            throw new BadRequestException("The module ID in the body must match the URL ID.");
        }

        return saveModule(module);
    }

    public List<Module> getAllModules() {
        return moduleRepository.getAllModules();
    }

    // Java Streams find modules by name or code without case sensitivity
    public List<Module> searchModulesByName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Search name must not be blank.");
        }

        String searchTerm = name.trim().toLowerCase(Locale.ROOT);
        return moduleRepository.getAllModules().stream()
                .filter(Objects::nonNull)
                .filter(module -> containsIgnoreCase(module.getModuleName(), searchTerm)
                        || containsIgnoreCase(module.getModuleCode(), searchTerm))
                .toList();
    }

    // Java Streams count all modules
    public long getTotalModuleCount() {
        return moduleRepository.getAllModules().stream().count();
    }

    // Optional shows when a module may not be found
    public Optional<Module> findModuleById(Long moduleId) {
        return moduleRepository.findModuleById(moduleId);
    }

    // Check that the module exists before deleting it
    public void deleteModuleById(Long moduleId) {
        if (!moduleExistsById(moduleId)) {
            throw new NotFoundException("Module with ID " + moduleId + " was not found.");
        }

        moduleRepository.deleteModuleById(moduleId);
    }

    public boolean moduleExistsById(Long moduleId) {
        return moduleRepository.moduleExistsById(moduleId);
    }

    private boolean containsIgnoreCase(String value, String searchTerm) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(searchTerm);
    }
}
