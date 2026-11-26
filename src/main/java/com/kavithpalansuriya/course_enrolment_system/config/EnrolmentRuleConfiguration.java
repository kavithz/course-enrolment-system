package com.kavithpalansuriya.course_enrolment_system.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.kavithpalansuriya.course_enrolment_system.service.rule.FullModuleEnrolmentRule;
import com.kavithpalansuriya.course_enrolment_system.service.rule.RejectWhenFullRule;
import com.kavithpalansuriya.course_enrolment_system.service.rule.WaitingListWhenFullRule;

@Configuration
public class EnrolmentRuleConfiguration {

    @Bean
    public FullModuleEnrolmentRule fullModuleEnrolmentRule(
            @Value("${enrolment.full-module-rule}") String fullModuleRule) {
        return switch (fullModuleRule) {
            case "waiting-list" -> new WaitingListWhenFullRule();
            case "reject" -> new RejectWhenFullRule();
            default -> throw new IllegalArgumentException(
                    "Unsupported value for enrolment.full-module-rule: '" + fullModuleRule
                            + "'. Supported values are 'waiting-list' and 'reject'.");
        };
    }
}
