package com.kavithpalansuriya.course_enrolment_system.service.rule;

import com.kavithpalansuriya.course_enrolment_system.model.Enrolment;

public interface FullModuleEnrolmentRule {
    Enrolment.Status getStatusWhenFull();
}
