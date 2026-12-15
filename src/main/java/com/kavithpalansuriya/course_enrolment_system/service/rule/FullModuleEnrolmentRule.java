package com.kavithpalansuriya.course_enrolment_system.service.rule;

import com.kavithpalansuriya.course_enrolment_system.model.Enrolment;

// This is the strategy pattern. It lets the app choose what to do when a module is full
public interface FullModuleEnrolmentRule {
    Enrolment.Status getStatusWhenFull();
}
