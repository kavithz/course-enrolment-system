package com.kavithpalansuriya.course_enrolment_system.service.rule;

import com.kavithpalansuriya.course_enrolment_system.model.Enrolment;

public class WaitingListWhenFullRule implements FullModuleEnrolmentRule {

    @Override
    public Enrolment.Status getStatusWhenFull() {
        return Enrolment.Status.WAITING;
    }
}
