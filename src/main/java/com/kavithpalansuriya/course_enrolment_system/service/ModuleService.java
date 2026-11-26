package com.kavithpalansuriya.course_enrolment_system.service;

import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.kavithpalansuriya.course_enrolment_system.model.Module;
import com.kavithpalansuriya.course_enrolment_system.repository.ModuleRepository;

@Service
public class ModuleService {
    private final ModuleRepository moduleRepository;

    public ModuleService(ModuleRepository moduleRepository) {
        this.moduleRepository = moduleRepository;
    }

    public Module saveModule(Module module) {
        return moduleRepository.saveModule(module);
    }

    public List<Module> getAllModules() {
        return moduleRepository.getAllModules();
    }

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

    public long getTotalModuleCount() {
        return moduleRepository.getAllModules().stream().count();
    }

    public Optional<Module> findModuleById(Long moduleId) {
        return moduleRepository.findModuleById(moduleId);
    }

    public void deleteModuleById(Long moduleId) {
        moduleRepository.deleteModuleById(moduleId);
    }

    public boolean moduleExistsById(Long moduleId) {
        return moduleRepository.moduleExistsById(moduleId);
    }

    private boolean containsIgnoreCase(String value, String searchTerm) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(searchTerm);
    }
}
