package com.arcoymetal.arcobackend.payroll.internal.application.port.out;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.arcoymetal.arcobackend.payroll.internal.domain.run.PayrollRun;

public interface PayrollRunRepository {

    PayrollRun save(PayrollRun payrollRun);

    Optional<PayrollRun> findById(UUID payrollRunId);

    boolean existsOverlappingRange(LocalDate periodStart, LocalDate periodEnd);

    List<UUID> findDraftRunIds();

    boolean existsFinalizedCoveringEmployeeDate(UUID employeeId, LocalDate date);

    boolean existsFinalizedCoveringAnyDate(LocalDate date);
}
