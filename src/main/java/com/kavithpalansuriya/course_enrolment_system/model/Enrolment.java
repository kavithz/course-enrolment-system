package com.kavithpalansuriya.course_enrolment_system.model;

import java.time.LocalDate;

// Connects a student to a module and records the enrolment details.
public class Enrolment {
    // These references connect this enrolment to the existing student and module.
    private Long enrolmentId;
    private Student student;
    private Module module;
    private LocalDate enrolmentDate;
    private Status status;

    // Shows whether the student has a place or is waiting for one.
    public enum Status {
        ENROLLED,
        WAITING
    }

    // Creates an enrolment using the supplied details.
    public Enrolment(Long enrolmentId, Student student, Module module, LocalDate enrolmentDate, Status status) {
        this.enrolmentId = enrolmentId;
        this.student = student;
        this.module = module;
        this.enrolmentDate = enrolmentDate;
        this.status = status;
    }

    //Getters and Setters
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
