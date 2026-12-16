package com.arcoymetal.arcobackend.payroll.internal.domain.calculation;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

public record EmployeePayrollCalculationInput(
        UUID employeeId,
        String fullName,
        String dui,
        String nit,
        String isss,
        String nup,
        String pensionFundInstitution,
        List<CompensationTrancheInput> tranches,
        AttendanceSummaryInput attendance,
        List<SalaryAdvanceInput> salaryAdvances
) {

    public EmployeePayrollCalculationInput(
            UUID employeeId,
            String fullName,
            String dui,
            String nit,
            String isss,
            String nup,
            String pensionFundInstitution,
            List<CompensationTrancheInput> tranches,
            AttendanceSummaryInput attendance
    ) {
        this(
                employeeId,
                fullName,
                dui,
                nit,
                isss,
                nup,
                pensionFundInstitution,
                tranches,
                attendance,
                List.of()
        );
    }

    public EmployeePayrollCalculationInput {
        Objects.requireNonNull(employeeId, "employeeId cannot be null");
        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException("fullName cannot be blank");
        }
        Objects.requireNonNull(tranches, "tranches cannot be null");
        if (tranches.isEmpty()) {
            throw new IllegalArgumentException("tranches cannot be empty");
        }
        tranches = List.copyOf(tranches);
        attendance = attendance != null ? attendance : AttendanceSummaryInput.empty();
        salaryAdvances = salaryAdvances != null ? List.copyOf(salaryAdvances) : List.of();
    }
}
