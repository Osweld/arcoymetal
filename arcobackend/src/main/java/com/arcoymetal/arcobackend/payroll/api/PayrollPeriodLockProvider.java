package com.arcoymetal.arcobackend.payroll.api;

import java.time.LocalDate;
import java.util.UUID;

public interface PayrollPeriodLockProvider {

    boolean isEmployeeDateLockedByFinalizedPayroll(UUID employeeId, LocalDate date);

    boolean isAnyDateLockedByFinalizedPayroll(LocalDate date);
}
