package com.arcoymetal.arcobackend.timeattendance.api;

import java.time.LocalDate;
import java.util.UUID;

/**
 * SPI implemented by the payroll module to report whether an attendance incident
 * date falls inside a finalized payroll period, without introducing a circular
 * dependency from timeattendance to payroll.
 */
public interface AttendancePayrollLockSpi {

    boolean isLockedByClosedPayroll(UUID employeeId, LocalDate incidentDate);
}
