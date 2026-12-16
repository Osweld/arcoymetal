package com.arcoymetal.arcobackend.payroll.api;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record PayrollFinalizedEvent(
        UUID payrollRunId,
        LocalDate periodStart,
        LocalDate periodEnd,
        Instant finalizedAt
) {
}
