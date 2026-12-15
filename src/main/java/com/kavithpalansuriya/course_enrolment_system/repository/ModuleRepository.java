package com.kavithpalansuriya.course_enrolment_system.repository;

import java.util.List;
import java.util.Optional;

import com.kavithpalansuriya.course_enrolment_system.model.Module;

// Defines how the service saves and reads modules
public interface ModuleRepository {

    Module saveModule(Module module);

    List<Module> getAllModules();

    // Optional shows when a module may not be found
    Optional<Module> findModuleById(Long moduleId);

    void deleteModuleById(Long moduleId);

    boolean moduleExistsById(Long moduleId);
}
