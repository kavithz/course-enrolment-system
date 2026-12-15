package com.kavithpalansuriya.course_enrolment_system.controller;

import java.util.List;
import java.util.Map;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.kavithpalansuriya.course_enrolment_system.exception.BadRequestException;
import com.kavithpalansuriya.course_enrolment_system.exception.NotFoundException;
import com.kavithpalansuriya.course_enrolment_system.model.Module;
import com.kavithpalansuriya.course_enrolment_system.service.ModuleService;

import io.swagger.v3.oas.annotations.Operation;

// Provides module web endpoints and sends work to ModuleService
@RestController
@RequestMapping("/modules")
public class ModuleController {
    private final ModuleService moduleService;

    // Spring supplies the service through the constructor
    public ModuleController(ModuleService moduleService) {
        this.moduleService = moduleService;
    }

    // Check the request then create the module and return it
    @Operation(summary = "Create a module")
    @PostMapping
    public ResponseEntity<?> createModule(@Valid @RequestBody Module module) {
        if (module == null || module.getModuleId() == null) {
            throw new BadRequestException("A module ID is required.");
        }

        Module savedModule = moduleService.createModule(module);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedModule);
    }

    // These endpoints list and search modules or return one module or a count
    @Operation(summary = "Get all modules")
    @GetMapping
    public ResponseEntity<List<Module>> getAllModules() {
        return ResponseEntity.ok(moduleService.getAllModules());
    }

    @Operation(summary = "Search modules by name or code")
    @GetMapping("/search")
    public ResponseEntity<?> searchModules(@RequestParam(required = false) String name) {
        if (name == null || name.isBlank()) {
            throw new BadRequestException("Search name must not be blank.");
        }

        return ResponseEntity.ok(moduleService.searchModulesByName(name));
    }

    @Operation(summary = "Get the total number of modules")
    @GetMapping("/summary")
    public ResponseEntity<Map<String, Long>> getModuleSummary() {
        return ResponseEntity.ok(Map.of("totalModules", moduleService.getTotalModuleCount()));
    }

    // Optional holds the module when found and the endpoint reports an error if it is missing
    @Operation(summary = "Get a module by ID")
    @GetMapping("/{id}")
    public ResponseEntity<?> getModuleById(@PathVariable Long id) {
        Module module = moduleService.findModuleById(id)
                .orElseThrow(() -> new NotFoundException("Module with ID " + id + " was not found."));
        return ResponseEntity.ok(module);
    }

    // These endpoints update a module or delete it
    @Operation(summary = "Update an existing module")
    @PutMapping("/{id}")
    public ResponseEntity<?> updateModule(@PathVariable Long id, @Valid @RequestBody Module module) {
        if (module == null) {
            throw new BadRequestException("A module request body is required.");
        }

        Module updatedModule = moduleService.updateModule(id, module);
        return ResponseEntity.ok(updatedModule);
    }

    @Operation(summary = "Delete a module by ID")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteModule(@PathVariable Long id) {
        moduleService.deleteModuleById(id);
        return ResponseEntity.noContent().build();
    }
}
