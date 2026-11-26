package com.kavithpalansuriya.course_enrolment_system.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import com.kavithpalansuriya.course_enrolment_system.exception.ConflictException;
import com.kavithpalansuriya.course_enrolment_system.model.Enrolment;
import com.kavithpalansuriya.course_enrolment_system.service.rule.FullModuleEnrolmentRule;
import com.kavithpalansuriya.course_enrolment_system.service.rule.RejectWhenFullRule;
import com.kavithpalansuriya.course_enrolment_system.service.rule.WaitingListWhenFullRule;

class EnrolmentRuleConfigurationTest {

    @Test
    void selectsWaitingListRuleWhenConfigured() {
        new ApplicationContextRunner()
                .withUserConfiguration(EnrolmentRuleConfiguration.class)
                .withPropertyValues("enrolment.full-module-rule=waiting-list")
                .run(context -> {
                    assertTrue(context.isRunning(), "The configuration context should start.");

                    FullModuleEnrolmentRule rule = context.getBean(FullModuleEnrolmentRule.class);
                    assertInstanceOf(WaitingListWhenFullRule.class, rule);
                    assertEquals(Enrolment.Status.WAITING, rule.getStatusWhenFull());
                });
    }

    @Test
    void selectsRejectRuleWhenConfigured() {
        new ApplicationContextRunner()
                .withUserConfiguration(EnrolmentRuleConfiguration.class)
                .withPropertyValues("enrolment.full-module-rule=reject")
                .run(context -> {
                    assertTrue(context.isRunning(), "The configuration context should start.");

                    FullModuleEnrolmentRule rule = context.getBean(FullModuleEnrolmentRule.class);
                    assertInstanceOf(RejectWhenFullRule.class, rule);
                    assertThrows(ConflictException.class, rule::getStatusWhenFull);
                });
    }

    @Test
    void failsToStartWhenRulePropertyIsUnsupported() {
        new ApplicationContextRunner()
                .withUserConfiguration(EnrolmentRuleConfiguration.class)
                .withPropertyValues("enrolment.full-module-rule=unknown-rule")
                .run(context -> {
                    Throwable startupFailure = context.getStartupFailure();
                    assertNotNull(startupFailure, "The configuration context should fail to start.");

                    IllegalArgumentException configurationError =
                            findIllegalArgumentCause(startupFailure);
                    assertNotNull(configurationError, "Startup should fail because the rule is unsupported.");
                    assertTrue(configurationError.getMessage().contains("unknown-rule"));
                    assertTrue(configurationError.getMessage().contains("waiting-list"));
                    assertTrue(configurationError.getMessage().contains("reject"));
                });
    }

    private IllegalArgumentException findIllegalArgumentCause(Throwable failure) {
        Throwable cause = failure;
        while (cause != null) {
            if (cause instanceof IllegalArgumentException illegalArgumentException) {
                return illegalArgumentException;
            }
            cause = cause.getCause();
        }
        return null;
    }
}
