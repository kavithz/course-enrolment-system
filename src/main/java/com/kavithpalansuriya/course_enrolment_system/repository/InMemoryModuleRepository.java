package com.kavithpalansuriya.course_enrolment_system.repository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import com.kavithpalansuriya.course_enrolment_system.model.Module;

@Repository
public class InMemoryModuleRepository implements ModuleRepository {
    private final Map<Long, Module> modules = new HashMap<>();

    @Override
    public Module saveModule(Module module) {
        modules.put(module.getModuleId(), module);
        return module;
    }

    @Override
    public List<Module> getAllModules() {
        return new ArrayList<>(modules.values());
    }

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
