package com.arcoymetal.arcobackend.payroll.internal.infrastructure.persistence.entity;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import com.arcoymetal.arcobackend.payroll.internal.domain.advance.SalaryAdvanceStatus;
import com.arcoymetal.arcobackend.shared.infrastructure.persistence.entity.AuditableEntity;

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
@Table(name = "salary_advances")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class SalaryAdvanceEntity extends AuditableEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "employee_id", nullable = false, updatable = false)
    private UUID employeeId;

    @Column(name = "advance_date", nullable = false)
    private LocalDate advanceDate;

    @Column(name = "amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Column(name = "notes", length = 300)
    private String notes;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private SalaryAdvanceStatus status;

    @Column(name = "applied_payroll_run_id")
    private UUID appliedPayrollRunId;

    @Column(name = "applied_amount", precision = 12, scale = 2)
    private BigDecimal appliedAmount;

    @Column(name = "applied_at")
    private Instant appliedAt;

    @Column(name = "cancelled_at")
    private Instant cancelledAt;

    @Column(name = "cancelled_by")
    private UUID cancelledBy;

    @Column(name = "cancellation_reason", length = 300)
    private String cancellationReason;

    public void updateState(
            SalaryAdvanceStatus status,
            UUID appliedPayrollRunId,
            BigDecimal appliedAmount,
            Instant appliedAt,
            Instant cancelledAt,
            UUID cancelledBy,
            String cancellationReason
    ) {
        this.status = status;
        this.appliedPayrollRunId = appliedPayrollRunId;
        this.appliedAmount = appliedAmount;
        this.appliedAt = appliedAt;
        this.cancelledAt = cancelledAt;
        this.cancelledBy = cancelledBy;
        this.cancellationReason = cancellationReason;
    }
}
