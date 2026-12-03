package com.arcoymetal.arcobackend.timeattendance.internal.infrastructure.persistence.adapter;

import java.time.LocalDate;
import java.util.UUID;

import org.springframework.stereotype.Component;

import com.arcoymetal.arcobackend.timeattendance.internal.application.port.out.AttendancePayrollLockChecker;

@Component
public class DefaultAttendancePayrollLockChecker implements AttendancePayrollLockChecker {

    @Override
    public boolean isLockedByClosedPayroll(UUID employeeId, LocalDate incidentDate) {
        return false;
    }
}
