package com.kavithpalansuriya.course_enrolment_system.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

// Stores module details. Private fields support encapsulation
public class Module {
    // Jakarta validation checks required text and prevents negative capacity or credits
    @NotNull
    private Long moduleId;
    @NotBlank
    private String moduleCode;
    @NotBlank
    private String moduleName;
    @PositiveOrZero
    private int capacity;
    @PositiveOrZero
    private int credits;

    // Create a module with the supplied details
    public Module(Long moduleId, String moduleCode, String moduleName, int capacity, int credits) {
        this.moduleId = moduleId;
        this.moduleCode = moduleCode;
        this.moduleName = moduleName;
        this.capacity = capacity;
        this.credits = credits;
    }

    // Getters and setters provide access to the private fields
    public Long getModuleId() {
        return moduleId;
    }

    public void setModuleId(Long moduleId) {
        this.moduleId = moduleId;
    }

    public String getModuleCode() {
        return moduleCode;
    }

    public void setModuleCode(String moduleCode) {
        this.moduleCode = moduleCode;
    }

    public String getModuleName() {
        return moduleName;
    }

    public void setModuleName(String moduleName) {
        this.moduleName = moduleName;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public int getCredits() {
        return credits;
    }

    public void setCredits(int credits) {
        this.credits = credits;
    }
}
