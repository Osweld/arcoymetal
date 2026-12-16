package com.arcoymetal.arcobackend.employee.api;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record PayrollCompensationTranche(
        UUID employmentPeriodId,
        LocalDate trancheStart,
        LocalDate trancheEnd,
        int coveredDays,
        String jobTitle,
        String contractType,
        BigDecimal baseSalary,
        LocalDate effectiveFrom
) {
}
