package com.kavithpalansuriya.course_enrolment_system.repository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import com.kavithpalansuriya.course_enrolment_system.model.Module;

// Spring creates this repository. A HashMap keeps modules in memory while the app runs
@Repository
public class InMemoryModuleRepository implements ModuleRepository {
    // The module ID is the HashMap key
    private final Map<Long, Module> modules = new HashMap<>();

    // These methods save and find modules. They can also remove modules
    @Override
    public Module saveModule(Module module) {
        modules.put(module.getModuleId(), module);
        return module;
    }

    @Override
    public List<Module> getAllModules() {
        return new ArrayList<>(modules.values());
    }

    // Optional clearly represents a missing module
    @Override
    public Optional<Module> findModuleById(Long moduleId) {
        return Optional.ofNullable(modules.get(moduleId));
    }

    @Override
    public void deleteModuleById(Long moduleId) {
        modules.remove(moduleId);
    }

    @Override
    public boolean moduleExistsById(Long moduleId) {
        return modules.containsKey(moduleId);
    }
}
