package com.kavithpalansuriya.course_enrolment_system.service.rule;

import com.kavithpalansuriya.course_enrolment_system.exception.ConflictException;
import com.kavithpalansuriya.course_enrolment_system.model.Enrolment;

// Strategy implementation that rejects an enrolment when capacity has been reached
public class RejectWhenFullRule implements FullModuleEnrolmentRule {

    // A full module cannot accept another student under this rule
    @Override
    public Enrolment.Status getStatusWhenFull() {
        throw new ConflictException("Cannot enrol student because the module is full.");
    }
}
