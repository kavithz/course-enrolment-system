package com.kavithpalansuriya.course_enrolment_system.service.rule;

import com.kavithpalansuriya.course_enrolment_system.model.Enrolment;

// Strategy implementation that accepts the request with waiting status when capacity is reached
public class WaitingListWhenFullRule implements FullModuleEnrolmentRule {

    // The enrolment is saved as waiting instead of taking an active place
    @Override
    public Enrolment.Status getStatusWhenFull() {
        return Enrolment.Status.WAITING;
    }
}
