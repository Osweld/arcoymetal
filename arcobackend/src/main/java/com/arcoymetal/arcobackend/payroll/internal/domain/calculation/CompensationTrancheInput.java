package com.arcoymetal.arcobackend.payroll.internal.domain.calculation;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

public record CompensationTrancheInput(
        UUID employmentPeriodId,
        LocalDate trancheStart,
        LocalDate trancheEnd,
        int coveredDays,
        String jobTitle,
        String contractType,
        BigDecimal baseSalary,
        LocalDate effectiveFrom
) {

    public CompensationTrancheInput {
        Objects.requireNonNull(employmentPeriodId, "employmentPeriodId cannot be null");
        Objects.requireNonNull(trancheStart, "trancheStart cannot be null");
        Objects.requireNonNull(trancheEnd, "trancheEnd cannot be null");
        if (trancheStart.isAfter(trancheEnd)) {
            throw new IllegalArgumentException("trancheStart cannot be after trancheEnd");
        }
        if (coveredDays <= 0) {
            throw new IllegalArgumentException("coveredDays must be positive");
        }
        if (jobTitle == null || jobTitle.isBlank()) {
            throw new IllegalArgumentException("jobTitle cannot be blank");
        }
        if (contractType == null || contractType.isBlank()) {
            throw new IllegalArgumentException("contractType cannot be blank");
        }
        Objects.requireNonNull(baseSalary, "baseSalary cannot be null");
        if (baseSalary.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("baseSalary cannot be negative");
        }
        Objects.requireNonNull(effectiveFrom, "effectiveFrom cannot be null");
    }
}
