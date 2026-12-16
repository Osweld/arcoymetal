package com.arcoymetal.arcobackend.payroll.internal.infrastructure.web.response;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record SalaryAdvanceResponse(
        UUID id,
        UUID employeeId,
        String employeeFullName,
        String employeeDui,
        LocalDate advanceDate,
        BigDecimal amount,
        String notes,
        String status,
        UUID appliedPayrollRunId,
        BigDecimal appliedAmount,
        Instant appliedAt,
        Instant cancelledAt,
        UUID cancelledBy,
        String cancellationReason
) {
}
