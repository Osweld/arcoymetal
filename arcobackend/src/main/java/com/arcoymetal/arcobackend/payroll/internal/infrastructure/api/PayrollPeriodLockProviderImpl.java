package com.arcoymetal.arcobackend.payroll.internal.infrastructure.api;

import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.arcoymetal.arcobackend.payroll.api.PayrollPeriodLockProvider;
import com.arcoymetal.arcobackend.payroll.internal.application.port.out.PayrollRunRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class PayrollPeriodLockProviderImpl implements PayrollPeriodLockProvider {

    private final PayrollRunRepository payrollRunRepository;

    @Override
    @Transactional(readOnly = true)
    public boolean isEmployeeDateLockedByFinalizedPayroll(UUID employeeId, LocalDate date) {
        Objects.requireNonNull(employeeId, "employeeId cannot be null");
        Objects.requireNonNull(date, "date cannot be null");
        return payrollRunRepository.existsFinalizedCoveringEmployeeDate(employeeId, date);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isAnyDateLockedByFinalizedPayroll(LocalDate date) {
        Objects.requireNonNull(date, "date cannot be null");
        return payrollRunRepository.existsFinalizedCoveringAnyDate(date);
    }
}
