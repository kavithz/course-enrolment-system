package com.kavithpalansuriya.course_enrolment_system.model;

import java.time.LocalDateTime;

// Saves enrolment details so they remain available after the enrolment changes or is deleted
public class EnrolmentHistory {
    // The event can show when an enrolment was created or deleted
    public enum EventType {
        CREATED,
        DELETED
    }

    // These fields store enrolment details and when the event happened
    private Long historyId;
    private Long enrolmentId;
    private Long studentId;
    private Long moduleId;
    private String moduleCode;
    private String moduleName;
    private EventType eventType;
    private Enrolment.Status enrolmentStatus;
    private LocalDateTime eventTimestamp;

    // Save the details that are current when the event happens
    public EnrolmentHistory(
            Long historyId,
            Long enrolmentId,
            Long studentId,
            Long moduleId,
            String moduleCode,
            String moduleName,
            EventType eventType,
            Enrolment.Status enrolmentStatus,
            LocalDateTime eventTimestamp) {
        this.historyId = historyId;
        this.enrolmentId = enrolmentId;
        this.studentId = studentId;
        this.moduleId = moduleId;
        this.moduleCode = moduleCode;
        this.moduleName = moduleName;
        this.eventType = eventType;
        this.enrolmentStatus = enrolmentStatus;
        this.eventTimestamp = eventTimestamp;
    }

    // Getters and setters provide access to the saved details
    public Long getHistoryId() {
        return historyId;
    }

    public void setHistoryId(Long historyId) {
        this.historyId = historyId;
    }

    public Long getEnrolmentId() {
        return enrolmentId;
    }

    public void setEnrolmentId(Long enrolmentId) {
        this.enrolmentId = enrolmentId;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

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

    public EventType getEventType() {
        return eventType;
    }

    public void setEventType(EventType eventType) {
        this.eventType = eventType;
    }

    public Enrolment.Status getEnrolmentStatus() {
        return enrolmentStatus;
    }

    public void setEnrolmentStatus(Enrolment.Status enrolmentStatus) {
        this.enrolmentStatus = enrolmentStatus;
    }

    public LocalDateTime getEventTimestamp() {
        return eventTimestamp;
    }

    public void setEventTimestamp(LocalDateTime eventTimestamp) {
        this.eventTimestamp = eventTimestamp;
    }
}
