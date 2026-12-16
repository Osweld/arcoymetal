package com.arcoymetal.arcobackend.payroll.internal.infrastructure.scheduling;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

@Configuration
@EnableScheduling
@ConditionalOnProperty(
        prefix = "arco.payroll.recalculation",
        name = "enabled",
        havingValue = "true",
        matchIfMissing = true
)
public class PayrollSchedulingConfig {
}
