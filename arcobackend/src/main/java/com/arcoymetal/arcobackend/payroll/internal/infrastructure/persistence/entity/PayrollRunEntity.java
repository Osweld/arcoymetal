package com.arcoymetal.arcobackend.payroll.internal.infrastructure.persistence.entity;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import com.arcoymetal.arcobackend.payroll.internal.domain.run.PayrollFrequency;
import com.arcoymetal.arcobackend.payroll.internal.domain.run.PayrollStatus;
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
@Table(name = "payroll_runs")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class PayrollRunEntity extends AuditableEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "period_start", nullable = false)
    private LocalDate periodStart;

    @Column(name = "period_end", nullable = false)
    private LocalDate periodEnd;

    @Enumerated(EnumType.STRING)
    @Column(name = "frequency", nullable = false, length = 20)
    private PayrollFrequency frequency;

    @Column(name = "description", nullable = false, length = 200)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private PayrollStatus status;

    @Column(name = "employee_count", nullable = false)
    private int employeeCount;

    @Column(name = "total_gross", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalGross;

    @Column(name = "total_deductions", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalDeductions;

    @Column(name = "total_net", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalNet;

    @Column(name = "total_employer_contributions", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalEmployerContributions;

    @Column(name = "last_calculated_at", nullable = false)
    private Instant lastCalculatedAt;

    @Column(name = "finalized_at")
    private Instant finalizedAt;

    @Column(name = "finalized_by")
    private UUID finalizedBy;

    public void updateSummaryState(
            PayrollStatus status,
            int employeeCount,
            BigDecimal totalGross,
            BigDecimal totalDeductions,
            BigDecimal totalNet,
            BigDecimal totalEmployerContributions,
            Instant lastCalculatedAt,
            Instant finalizedAt,
            UUID finalizedBy
    ) {
        this.status = status;
        this.employeeCount = employeeCount;
        this.totalGross = totalGross;
        this.totalDeductions = totalDeductions;
        this.totalNet = totalNet;
        this.totalEmployerContributions = totalEmployerContributions;
        this.lastCalculatedAt = lastCalculatedAt;
        this.finalizedAt = finalizedAt;
        this.finalizedBy = finalizedBy;
    }
}
