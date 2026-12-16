package com.arcoymetal.arcobackend.payroll.internal.infrastructure.web.response;

import java.math.BigDecimal;
import java.util.UUID;

public record PayrollItemSummaryResponse(
        UUID id,
        UUID employeeId,
        String employeeFullName,
        String employeeDui,
        String contractType,
        String jobTitle,
        BigDecimal referenceBaseSalary,
        int coveredDays,
        BigDecimal grossEarnings,
        BigDecimal attendanceDeductions,
        BigDecimal isssEmployee,
        BigDecimal afpEmployee,
        BigDecimal isrWithholding,
        BigDecimal totalDeductions,
        BigDecimal netPay,
        BigDecimal employerContributions
) {
}
