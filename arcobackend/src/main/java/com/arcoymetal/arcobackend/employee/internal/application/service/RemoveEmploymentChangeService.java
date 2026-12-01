package com.arcoymetal.arcobackend.employee.internal.application.service;

import java.time.Clock;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.arcoymetal.arcobackend.employee.internal.application.command.RemoveEmploymentChangeCommand;
import com.arcoymetal.arcobackend.employee.internal.application.dto.EmploymentChangeRemovalAuditRecord;
import com.arcoymetal.arcobackend.employee.internal.application.port.in.RemoveEmploymentChangeUseCase;
import com.arcoymetal.arcobackend.employee.internal.application.port.out.EmploymentChangePayrollLockChecker;
import com.arcoymetal.arcobackend.employee.internal.application.port.out.EmploymentPeriodRepository;
import com.arcoymetal.arcobackend.employee.internal.domain.employment.EmploymentChange;
import com.arcoymetal.arcobackend.employee.internal.domain.employment.EmploymentChangeId;
import com.arcoymetal.arcobackend.employee.internal.domain.employment.EmploymentPeriod;
import com.arcoymetal.arcobackend.employee.internal.domain.exception.EmploymentChangeLockedByPayrollException;
import com.arcoymetal.arcobackend.employee.internal.domain.exception.EmploymentChangeNotFoundException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RemoveEmploymentChangeService implements RemoveEmploymentChangeUseCase {

    private static final Logger log = LoggerFactory.getLogger(RemoveEmploymentChangeService.class);

    private final EmploymentPeriodRepository employmentPeriodRepository;
    private final EmploymentChangePayrollLockChecker payrollLockChecker;
    private final Clock clock;

    @Override
    @Transactional
    public void removeChange(RemoveEmploymentChangeCommand command) {
        Objects.requireNonNull(command, "RemoveEmploymentChangeCommand cannot be null");

        EmploymentPeriod period = employmentPeriodRepository.findById(command.employmentPeriodId());
        EmploymentChangeId targetId = new EmploymentChangeId(command.employmentChangeId());

        EmploymentChange targetChange = period.getEmploymentChanges().stream()
                .filter(c -> c.getEmploymentChangeId().equals(targetId))
                .findFirst()
                .orElseThrow(() -> new EmploymentChangeNotFoundException(command.employmentChangeId()));

        period.removeLatestChange(targetId);

        if (payrollLockChecker.isLockedByClosedPayroll(
                period.getEmployeeId().value(),
                period.getEmploymentId().value(),
                targetChange.getEffectiveFrom().value())) {
            throw new EmploymentChangeLockedByPayrollException();
        }

        boolean wasInitialChange = period.getEmploymentChanges().size() == 1
                || targetChange.getEffectiveFrom().value().equals(period.getStartDate().value());

        Instant removedAt = Instant.now(clock);
        EmploymentChangeRemovalAuditRecord auditRecord = new EmploymentChangeRemovalAuditRecord(
                UUID.randomUUID(),
                period.getEmploymentId().value(),
                targetChange.getEmploymentChangeId().value(),
                period.getEmployeeId().value(),
                targetChange.getJobTitle().value(),
                targetChange.getContractType(),
                targetChange.getBaseSalary().value(),
                targetChange.getEffectiveFrom().value(),
                wasInitialChange,
                command.reason(),
                command.actorUserId(),
                removedAt
        );

        employmentPeriodRepository.recordChangeRemovalAudit(auditRecord);
        employmentPeriodRepository.deleteChange(command.employmentChangeId());

        log.info(
                "EmploymentChange removed: changeId={}, periodId={}, employeeId={}, wasInitial={}, removedBy={}, reason={}",
                targetChange.getEmploymentChangeId().value(),
                period.getEmploymentId().value(),
                period.getEmployeeId().value(),
                wasInitialChange,
                command.actorUserId(),
                command.reason()
        );
    }
}
