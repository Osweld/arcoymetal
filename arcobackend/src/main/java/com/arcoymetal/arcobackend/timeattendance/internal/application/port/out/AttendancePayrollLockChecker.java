package com.arcoymetal.arcobackend.timeattendance.internal.application.port.out;

import java.time.LocalDate;
import java.util.UUID;

public interface AttendancePayrollLockChecker {

    boolean isLockedByClosedPayroll(UUID employeeId, LocalDate incidentDate);
}
