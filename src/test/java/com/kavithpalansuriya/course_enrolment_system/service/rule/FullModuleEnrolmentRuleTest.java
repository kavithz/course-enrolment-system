package com.kavithpalansuriya.course_enrolment_system.service.rule;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import com.kavithpalansuriya.course_enrolment_system.exception.ConflictException;
import com.kavithpalansuriya.course_enrolment_system.model.Enrolment;

class FullModuleEnrolmentRuleTest {

    @Test
    void waitingListRuleReturnsWaitingStatus() {
        // A full module uses the waiting-list status with this rule
        WaitingListWhenFullRule rule = new WaitingListWhenFullRule();

        assertEquals(Enrolment.Status.WAITING, rule.getStatusWhenFull());
    }

    @Test
    void rejectRuleThrowsWhenModuleIsFull() {
        // The reject rule signals that enrolment cannot proceed
        RejectWhenFullRule rule = new RejectWhenFullRule();

        ConflictException exception = assertThrows(ConflictException.class, rule::getStatusWhenFull);

        assertEquals("Cannot enrol student because the module is full.", exception.getMessage());
    }
}
