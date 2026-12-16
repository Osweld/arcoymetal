package com.arcoymetal.arcobackend.payroll.internal.domain.calculation;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

public record SalaryAdvanceInput(
        UUID advanceId,
        LocalDate advanceDate,
        BigDecimal amount,
        String notes
) {

    public SalaryAdvanceInput {
        Objects.requireNonNull(advanceId, "advanceId cannot be null");
        Objects.requireNonNull(advanceDate, "advanceDate cannot be null");
        Objects.requireNonNull(amount, "amount cannot be null");
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Salary advance amount must be positive");
        }
    }
}
