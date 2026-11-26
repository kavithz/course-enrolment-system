package com.kavithpalansuriya.course_enrolment_system.service.rule;

import com.kavithpalansuriya.course_enrolment_system.exception.ConflictException;
import com.kavithpalansuriya.course_enrolment_system.model.Enrolment;

public class RejectWhenFullRule implements FullModuleEnrolmentRule {

    @Override
    public Enrolment.Status getStatusWhenFull() {
        throw new ConflictException("Cannot enrol student because the module is full.");
    }
}
