package com.arcoymetal.arcobackend.payroll.internal.infrastructure.api;

import java.time.LocalDate;
import java.util.UUID;

import org.springframework.stereotype.Component;

import com.arcoymetal.arcobackend.employee.api.EmploymentPayrollLockSpi;
import com.arcoymetal.arcobackend.payroll.api.PayrollPeriodLockProvider;
import com.arcoymetal.arcobackend.timeattendance.api.AttendancePayrollLockSpi;

import lombok.RequiredArgsConstructor;

/**
 * Bridges payroll's finalized period locks to employee and timeattendance via their
 * respective SPI contracts, preserving a cycle-free Spring Modulith dependency graph.
 */
@Component
@RequiredArgsConstructor
public class PayrollLockSpiBridge implements EmploymentPayrollLockSpi, AttendancePayrollLockSpi {

    private final PayrollPeriodLockProvider lockProvider;

    @Override
    public boolean isLockedByClosedPayroll(UUID employeeId, UUID employmentPeriodId, LocalDate effectiveFrom) {
        return lockProvider.isEmployeeDateLockedByFinalizedPayroll(employeeId, effectiveFrom);
    }

    @Override
    public boolean isLockedByClosedPayroll(UUID employeeId, LocalDate incidentDate) {
        return lockProvider.isEmployeeDateLockedByFinalizedPayroll(employeeId, incidentDate);
    }
}
