package com.arcoymetal.arcobackend.payroll.internal.application.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record PayrollItemDetails(
        UUID id,
        UUID payrollRunId,
        UUID employeeId,
        String employeeFullName,
        String employeeDui,
        String employeeNit,
        String employeeIsss,
        String employeeNup,
        String pensionFundInstitution,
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
        BigDecimal employerContributions,
        List<PayrollLineItemDetails> lineItems
) {
}
