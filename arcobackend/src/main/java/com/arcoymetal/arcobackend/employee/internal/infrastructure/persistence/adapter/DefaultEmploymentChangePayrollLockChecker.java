package com.arcoymetal.arcobackend.employee.internal.infrastructure.persistence.adapter;

import java.time.LocalDate;
import java.util.UUID;

import org.springframework.stereotype.Component;

import com.arcoymetal.arcobackend.employee.internal.application.port.out.EmploymentChangePayrollLockChecker;

@Component
public class DefaultEmploymentChangePayrollLockChecker implements EmploymentChangePayrollLockChecker {

    @Override
    public boolean isLockedByClosedPayroll(UUID employeeId, UUID employmentPeriodId, LocalDate effectiveFrom) {
        return false;
    }
}
