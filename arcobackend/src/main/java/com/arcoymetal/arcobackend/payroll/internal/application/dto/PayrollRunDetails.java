package com.arcoymetal.arcobackend.payroll.internal.application.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import com.arcoymetal.arcobackend.payroll.internal.domain.run.PayrollFrequency;
import com.arcoymetal.arcobackend.payroll.internal.domain.run.PayrollStatus;

public record PayrollRunDetails(
        UUID id,
        LocalDate periodStart,
        LocalDate periodEnd,
        PayrollFrequency frequency,
        String description,
        PayrollStatus status,
        int employeeCount,
        BigDecimal totalGross,
        BigDecimal totalDeductions,
        BigDecimal totalNet,
        BigDecimal totalEmployerContributions,
        Instant lastCalculatedAt,
        Instant finalizedAt,
        UUID finalizedBy,
        List<PayrollItemSummaryDetails> items
) {
}
