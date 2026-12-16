package com.arcoymetal.arcobackend.payroll.internal.domain.calculation;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import com.arcoymetal.arcobackend.payroll.internal.domain.run.PayrollItem;

public record EmployeePayrollCalculationResult(
        PayrollItem item,
        Map<UUID, BigDecimal> appliedAdvanceAmounts
) {

    public EmployeePayrollCalculationResult {
        Objects.requireNonNull(item, "item cannot be null");
        appliedAdvanceAmounts = appliedAdvanceAmounts != null ? Map.copyOf(appliedAdvanceAmounts) : Map.of();
    }
}
