package com.arcoymetal.arcobackend.employee.internal.infrastructure.persistence.entity;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import com.arcoymetal.arcobackend.employee.internal.domain.employment.ContractType;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "employment_change_removal_audit")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class EmploymentChangeRemovalAuditEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "employment_period_id", nullable = false, updatable = false)
    private UUID employmentPeriodId;

    @Column(name = "employment_change_id", nullable = false, updatable = false)
    private UUID employmentChangeId;

    @Column(name = "employee_id", nullable = false, updatable = false)
    private UUID employeeId;

    @Column(name = "job_title", nullable = false, length = 100, updatable = false)
    private String jobTitle;

    @Enumerated(EnumType.STRING)
    @Column(name = "contract_type", nullable = false, length = 30, updatable = false)
    private ContractType contractType;

    @Column(name = "base_salary", nullable = false, precision = 12, scale = 2, updatable = false)
    private BigDecimal baseSalary;

    @Column(name = "effective_from", nullable = false, updatable = false)
    private LocalDate effectiveFrom;

    @Column(name = "was_initial_change", nullable = false, updatable = false)
    private boolean wasInitialChange;

    @Column(name = "removal_reason", nullable = false, length = 255, updatable = false)
    private String removalReason;

    @Column(name = "removed_by", updatable = false)
    private UUID removedBy;

    @Column(name = "removed_at", nullable = false, updatable = false)
    private Instant removedAt;
}
