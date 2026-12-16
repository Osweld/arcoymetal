package com.arcoymetal.arcobackend.employee.api;

import java.time.LocalDate;
import java.util.UUID;

/**
 * SPI implemented by the payroll module to report whether an employment change
 * effective date falls inside a finalized payroll period, without introducing
 * a circular dependency from employee to payroll.
 */
public interface EmploymentPayrollLockSpi {

    boolean isLockedByClosedPayroll(UUID employeeId, UUID employmentPeriodId, LocalDate effectiveFrom);
}
