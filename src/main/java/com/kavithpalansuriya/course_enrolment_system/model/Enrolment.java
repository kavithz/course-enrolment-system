package com.kavithpalansuriya.course_enrolment_system.model;

import java.time.LocalDate;

// Links a student to a module and stores the enrolment details
public class Enrolment {
    // Private fields keep data inside the class. Getters and setters provide access
    private Long enrolmentId;
    private Student student;
    private Module module;
    private LocalDate enrolmentDate;
    private Status status;

    // The status can be enrolled or waiting
    public enum Status {
        ENROLLED,
        WAITING
    }

    // Create an enrolment with the supplied details
    public Enrolment(Long enrolmentId, Student student, Module module, LocalDate enrolmentDate, Status status) {
        this.enrolmentId = enrolmentId;
        this.student = student;
        this.module = module;
        this.enrolmentDate = enrolmentDate;
        this.status = status;
    }

    // Getters and setters provide access to the enrolment fields
    public Long getEnrolmentId() {
        return enrolmentId;
    }

    public void setEnrolmentId(Long enrolmentId) {
        this.enrolmentId = enrolmentId;
    }

    public Student getStudent() {
        return student;
    }

    public void setStudent(Student student) {
        this.student = student;
    }

    public Module getModule() {
        return module;
    }

    public void setModule(Module module) {
        this.module = module;
    }

    public LocalDate getEnrolmentDate() {
        return enrolmentDate;
    }

    public void setEnrolmentDate(LocalDate enrolmentDate) {
        this.enrolmentDate = enrolmentDate;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }
}
