package com.arcoymetal.arcobackend.employee.internal.infrastructure.persistence.adapter;

import java.time.LocalDate;
import java.util.UUID;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Component;

import com.arcoymetal.arcobackend.employee.api.EmploymentPayrollLockSpi;
import com.arcoymetal.arcobackend.employee.internal.application.port.out.EmploymentChangePayrollLockChecker;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class DefaultEmploymentChangePayrollLockChecker implements EmploymentChangePayrollLockChecker {

    private final ObjectProvider<EmploymentPayrollLockSpi> payrollLockSpiProvider;

    @Override
    public boolean isLockedByClosedPayroll(UUID employeeId, UUID employmentPeriodId, LocalDate effectiveFrom) {
        EmploymentPayrollLockSpi spi = payrollLockSpiProvider.getIfAvailable();
        return spi != null && spi.isLockedByClosedPayroll(employeeId, employmentPeriodId, effectiveFrom);
    }
}
