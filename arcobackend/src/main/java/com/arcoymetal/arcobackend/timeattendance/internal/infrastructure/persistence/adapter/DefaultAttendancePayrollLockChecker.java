package com.arcoymetal.arcobackend.timeattendance.internal.infrastructure.persistence.adapter;

import java.time.LocalDate;
import java.util.UUID;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Component;

import com.arcoymetal.arcobackend.timeattendance.api.AttendancePayrollLockSpi;
import com.arcoymetal.arcobackend.timeattendance.internal.application.port.out.AttendancePayrollLockChecker;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class DefaultAttendancePayrollLockChecker implements AttendancePayrollLockChecker {

    private final ObjectProvider<AttendancePayrollLockSpi> payrollLockSpiProvider;

    @Override
    public boolean isLockedByClosedPayroll(UUID employeeId, LocalDate incidentDate) {
        AttendancePayrollLockSpi spi = payrollLockSpiProvider.getIfAvailable();
        return spi != null && spi.isLockedByClosedPayroll(employeeId, incidentDate);
    }
}
