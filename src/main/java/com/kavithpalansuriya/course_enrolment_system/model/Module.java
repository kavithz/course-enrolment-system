package com.kavithpalansuriya.course_enrolment_system.model;

// Represents a course module and its basic details
public class Module {
    // These fields describe the module and its enrolment limits and credits
    private Long moduleId;
    private String moduleCode;
    private String moduleName;
    private int capacity;
    private int credits;

    // Creates a module using the supplied details
    public Module(Long moduleId, String moduleCode, String moduleName, int capacity, int credits) {
        this.moduleId = moduleId;
        this.moduleCode = moduleCode;
        this.moduleName = moduleName;
        this.capacity = capacity;
        this.credits = credits;
    }

    //Getters and Setters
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
