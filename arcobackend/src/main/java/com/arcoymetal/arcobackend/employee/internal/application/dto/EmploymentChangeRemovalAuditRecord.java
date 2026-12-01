package com.arcoymetal.arcobackend.employee.internal.application.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

import com.arcoymetal.arcobackend.employee.internal.domain.employment.ContractType;

public record EmploymentChangeRemovalAuditRecord(
        UUID id,
        UUID employmentPeriodId,
        UUID employmentChangeId,
        UUID employeeId,
        String jobTitle,
        ContractType contractType,
        BigDecimal baseSalary,
        LocalDate effectiveFrom,
        boolean wasInitialChange,
        String removalReason,
        UUID removedBy,
        Instant removedAt
) {
    public EmploymentChangeRemovalAuditRecord {
        Objects.requireNonNull(id, "Audit ID cannot be null");
        Objects.requireNonNull(employmentPeriodId, "EmploymentPeriodId cannot be null");
        Objects.requireNonNull(employmentChangeId, "EmploymentChangeId cannot be null");
        Objects.requireNonNull(employeeId, "EmployeeId cannot be null");
        Objects.requireNonNull(jobTitle, "JobTitle cannot be null");
        Objects.requireNonNull(contractType, "ContractType cannot be null");
        Objects.requireNonNull(baseSalary, "BaseSalary cannot be null");
        Objects.requireNonNull(effectiveFrom, "EffectiveFrom cannot be null");
        Objects.requireNonNull(removalReason, "RemovalReason cannot be null");
        Objects.requireNonNull(removedAt, "RemovedAt cannot be null");
    }
}
