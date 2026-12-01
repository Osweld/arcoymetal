package com.arcoymetal.arcobackend.employee.internal.application.port.out;

import java.time.LocalDate;
import java.util.UUID;

public interface EmploymentChangePayrollLockChecker {

    boolean isLockedByClosedPayroll(UUID employeeId, UUID employmentPeriodId, LocalDate effectiveFrom);

}
