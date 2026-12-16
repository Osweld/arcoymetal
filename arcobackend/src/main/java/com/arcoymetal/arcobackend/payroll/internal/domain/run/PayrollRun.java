package com.arcoymetal.arcobackend.payroll.internal.domain.run;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

import com.arcoymetal.arcobackend.payroll.internal.domain.exception.PayrollAlreadyFinalizedException;
import com.arcoymetal.arcobackend.payroll.internal.domain.exception.PayrollCannotBeFinalizedException;

public final class PayrollRun {

    public static final BigDecimal ZERO = new BigDecimal("0.00");

    private final PayrollRunId id;
    private final LocalDate periodStart;
    private final LocalDate periodEnd;
    private final PayrollFrequency frequency;
    private final String description;
    private PayrollStatus status;
    private int employeeCount;
    private BigDecimal totalGross;
    private BigDecimal totalDeductions;
    private BigDecimal totalNet;
    private BigDecimal totalEmployerContributions;
    private Instant lastCalculatedAt;
    private Instant finalizedAt;
    private UUID finalizedBy;
    private List<PayrollItem> items;

    private PayrollRun(
            PayrollRunId id,
            LocalDate periodStart,
            LocalDate periodEnd,
            PayrollFrequency frequency,
            String description,
            PayrollStatus status,
            int employeeCount,
            BigDecimal totalGross,
            BigDecimal totalDeductions,
            BigDecimal totalNet,
            BigDecimal totalEmployerContributions,
            Instant lastCalculatedAt,
            Instant finalizedAt,
            UUID finalizedBy,
            List<PayrollItem> items
    ) {
        this.id = Objects.requireNonNull(id, "PayrollRun id cannot be null");
        this.periodStart = Objects.requireNonNull(periodStart, "periodStart cannot be null");
        this.periodEnd = Objects.requireNonNull(periodEnd, "periodEnd cannot be null");
        if (periodStart.isAfter(periodEnd)) {
            throw new IllegalArgumentException("La fecha de inicio no puede ser posterior a la fecha de fin.");
        }
        this.frequency = Objects.requireNonNull(frequency, "frequency cannot be null");
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("La descripción de la planilla es obligatoria.");
        }
        String trimmedDescription = description.trim();
        if (trimmedDescription.length() > 200) {
            throw new IllegalArgumentException("La descripción no puede superar los 200 caracteres.");
        }
        this.description = trimmedDescription;
        this.status = Objects.requireNonNull(status, "status cannot be null");
        if (employeeCount < 0) {
            throw new IllegalArgumentException("employeeCount cannot be negative");
        }
        this.employeeCount = employeeCount;
        this.totalGross = normalizeMoney(totalGross, "totalGross");
        this.totalDeductions = normalizeMoney(totalDeductions, "totalDeductions");
        this.totalNet = normalizeMoney(totalNet, "totalNet");
        this.totalEmployerContributions = normalizeMoney(totalEmployerContributions, "totalEmployerContributions");
        this.lastCalculatedAt = Objects.requireNonNull(lastCalculatedAt, "lastCalculatedAt cannot be null");
        this.finalizedAt = finalizedAt;
        this.finalizedBy = finalizedBy;
        this.items = new ArrayList<>(Objects.requireNonNull(items, "items cannot be null"));
    }

    public static PayrollRun createDraft(
            LocalDate periodStart,
            LocalDate periodEnd,
            PayrollFrequency frequency,
            String description,
            List<PayrollItem> initialItems,
            Instant calculatedAt
    ) {
        Objects.requireNonNull(initialItems, "initialItems cannot be null");
        Objects.requireNonNull(calculatedAt, "calculatedAt cannot be null");

        PayrollRun run = new PayrollRun(
                PayrollRunId.generate(),
                periodStart,
                periodEnd,
                frequency,
                description,
                PayrollStatus.DRAFT,
                0,
                ZERO,
                ZERO,
                ZERO,
                ZERO,
                calculatedAt,
                null,
                null,
                List.of()
        );
        run.replaceCalculatedItems(initialItems, calculatedAt);
        return run;
    }

    public static PayrollRun reconstitute(
            PayrollRunId id,
            LocalDate periodStart,
            LocalDate periodEnd,
            PayrollFrequency frequency,
            String description,
            PayrollStatus status,
            int employeeCount,
            BigDecimal totalGross,
            BigDecimal totalDeductions,
            BigDecimal totalNet,
            BigDecimal totalEmployerContributions,
            Instant lastCalculatedAt,
            Instant finalizedAt,
            UUID finalizedBy,
            List<PayrollItem> items
    ) {
        return new PayrollRun(
                id,
                periodStart,
                periodEnd,
                frequency,
                description,
                status,
                employeeCount,
                totalGross,
                totalDeductions,
                totalNet,
                totalEmployerContributions,
                lastCalculatedAt,
                finalizedAt,
                finalizedBy,
                items
        );
    }

    public void replaceCalculatedItems(List<PayrollItem> newItems, Instant calculatedAt) {
        ensureDraft();
        Objects.requireNonNull(newItems, "newItems cannot be null");
        Objects.requireNonNull(calculatedAt, "calculatedAt cannot be null");

        Set<UUID> seenEmployees = new HashSet<>();
        BigDecimal grossSum = ZERO;
        BigDecimal deductionsSum = ZERO;
        BigDecimal netSum = ZERO;
        BigDecimal employerSum = ZERO;

        for (PayrollItem item : newItems) {
            Objects.requireNonNull(item, "PayrollItem cannot be null");
            if (!seenEmployees.add(item.getEmployeeId())) {
                throw new IllegalArgumentException(
                        "Empleado duplicado en la misma planilla: " + item.getEmployeeId()
                );
            }
            grossSum = grossSum.add(item.getGrossEarnings());
            deductionsSum = deductionsSum.add(item.getTotalDeductions());
            netSum = netSum.add(item.getNetPay());
            employerSum = employerSum.add(item.getEmployerContributions());
        }

        this.items = new ArrayList<>(newItems);
        this.employeeCount = this.items.size();
        this.totalGross = grossSum.setScale(2, RoundingMode.HALF_UP);
        this.totalDeductions = deductionsSum.setScale(2, RoundingMode.HALF_UP);
        this.totalNet = netSum.setScale(2, RoundingMode.HALF_UP);
        this.totalEmployerContributions = employerSum.setScale(2, RoundingMode.HALF_UP);
        this.lastCalculatedAt = calculatedAt;
    }

    public void finalizeRun(UUID finalizedByUserId, Instant finalizedAt) {
        ensureDraft();
        Objects.requireNonNull(finalizedByUserId, "finalizedByUserId cannot be null");
        Objects.requireNonNull(finalizedAt, "finalizedAt cannot be null");

        if (this.items.isEmpty()) {
            throw new PayrollCannotBeFinalizedException(
                    "No se puede finalizar una planilla sin boletas de empleados calculadas."
            );
        }

        this.status = PayrollStatus.FINALIZED;
        this.finalizedBy = finalizedByUserId;
        this.finalizedAt = finalizedAt;
    }

    public boolean isDraft() {
        return this.status == PayrollStatus.DRAFT;
    }

    public boolean isFinalized() {
        return this.status == PayrollStatus.FINALIZED;
    }

    private void ensureDraft() {
        if (this.status == PayrollStatus.FINALIZED) {
            throw new PayrollAlreadyFinalizedException(this.id.value());
        }
    }

    private static BigDecimal normalizeMoney(BigDecimal value, String fieldName) {
        Objects.requireNonNull(value, fieldName + " cannot be null");
        if (value.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(fieldName + " cannot be negative");
        }
        return value.setScale(2, RoundingMode.HALF_UP);
    }

    public PayrollRunId getId() {
        return id;
    }

    public LocalDate getPeriodStart() {
        return periodStart;
    }

    public LocalDate getPeriodEnd() {
        return periodEnd;
    }

    public PayrollFrequency getFrequency() {
        return frequency;
    }

    public String getDescription() {
        return description;
    }

    public PayrollStatus getStatus() {
        return status;
    }

    public int getEmployeeCount() {
        return employeeCount;
    }

    public BigDecimal getTotalGross() {
        return totalGross;
    }

    public BigDecimal getTotalDeductions() {
        return totalDeductions;
    }

    public BigDecimal getTotalNet() {
        return totalNet;
    }

    public BigDecimal getTotalEmployerContributions() {
        return totalEmployerContributions;
    }

    public Instant getLastCalculatedAt() {
        return lastCalculatedAt;
    }

    public Instant getFinalizedAt() {
        return finalizedAt;
    }

    public UUID getFinalizedBy() {
        return finalizedBy;
    }

    public List<PayrollItem> getItems() {
        return List.copyOf(items);
    }
}
