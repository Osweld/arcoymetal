package com.arcoymetal.arcobackend.payroll.internal.application.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import com.arcoymetal.arcobackend.payroll.internal.domain.advance.SalaryAdvanceStatus;

public record SalaryAdvanceDetails(
        UUID id,
        UUID employeeId,
        String employeeFullName,
        String employeeDui,
        LocalDate advanceDate,
        BigDecimal amount,
        String notes,
        SalaryAdvanceStatus status,
        UUID appliedPayrollRunId,
        BigDecimal appliedAmount,
        Instant appliedAt,
        Instant cancelledAt,
        UUID cancelledBy,
        String cancellationReason
) {
}
