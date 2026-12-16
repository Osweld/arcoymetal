package com.arcoymetal.arcobackend.payroll.internal.infrastructure.web.response;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record PayrollRunDetailResponse(
        UUID id,
        LocalDate periodStart,
        LocalDate periodEnd,
        String frequency,
        String description,
        String status,
        int employeeCount,
        BigDecimal totalGross,
        BigDecimal totalDeductions,
        BigDecimal totalNet,
        BigDecimal totalEmployerContributions,
        Instant lastCalculatedAt,
        Instant finalizedAt,
        UUID finalizedBy,
        List<PayrollItemSummaryResponse> items
) {
}
