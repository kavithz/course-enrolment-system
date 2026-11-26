package com.kavithpalansuriya.course_enrolment_system.repository;

import java.util.List;
import java.util.Optional;

import com.kavithpalansuriya.course_enrolment_system.model.Module;

public interface ModuleRepository {

    // Save a module and return the saved module
    Module saveModule(Module module);

    // Return all modules
    List<Module> getAllModules();

    // Return the module if one with this ID is found
    Optional<Module> findModuleById(Long moduleId);

    // Delete the module with this ID
    void deleteModuleById(Long moduleId);

    // Check whether a module with this ID exists
    boolean moduleExistsById(Long moduleId);
}
