package com.arcoymetal.arcobackend.payroll.internal.domain.advance;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

import com.arcoymetal.arcobackend.payroll.internal.domain.exception.InvalidSalaryAdvanceStateException;

public final class SalaryAdvance {

    private final SalaryAdvanceId id;
    private final UUID employeeId;
    private final LocalDate advanceDate;
    private final BigDecimal amount;
    private final String notes;
    private SalaryAdvanceStatus status;
    private UUID appliedPayrollRunId;
    private BigDecimal appliedAmount;
    private Instant appliedAt;
    private Instant cancelledAt;
    private UUID cancelledBy;
    private String cancellationReason;

    private SalaryAdvance(
            SalaryAdvanceId id,
            UUID employeeId,
            LocalDate advanceDate,
            BigDecimal amount,
            String notes,
            SalaryAdvanceStatus status,
            UUID appliedPayrollRunId,
            BigDecimal appliedAmount,
            Instant appliedAt,
            Instant cancelledAt,
            UUID cancelledBy,
            String cancellationReason
    ) {
        this.id = Objects.requireNonNull(id, "SalaryAdvance id cannot be null");
        this.employeeId = Objects.requireNonNull(employeeId, "employeeId cannot be null");
        this.advanceDate = Objects.requireNonNull(advanceDate, "advanceDate cannot be null");
        Objects.requireNonNull(amount, "amount cannot be null");
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El monto del adelanto salarial debe ser mayor a cero.");
        }
        this.amount = amount.setScale(2, RoundingMode.HALF_UP);
        this.notes = normalizeOptionalText(notes, 300, "Las notas");
        this.status = Objects.requireNonNull(status, "status cannot be null");
        this.appliedPayrollRunId = appliedPayrollRunId;
        this.appliedAmount = appliedAmount != null ? appliedAmount.setScale(2, RoundingMode.HALF_UP) : null;
        this.appliedAt = appliedAt;
        this.cancelledAt = cancelledAt;
        this.cancelledBy = cancelledBy;
        this.cancellationReason = normalizeOptionalText(cancellationReason, 300, "El motivo de anulación");
    }

    public static SalaryAdvance create(
            UUID employeeId,
            LocalDate advanceDate,
            BigDecimal amount,
            String notes
    ) {
        return new SalaryAdvance(
                SalaryAdvanceId.generate(),
                employeeId,
                advanceDate,
                amount,
                notes,
                SalaryAdvanceStatus.PENDING,
                null,
                null,
                null,
                null,
                null,
                null
        );
    }

    public static SalaryAdvance reconstitute(
            SalaryAdvanceId id,
            UUID employeeId,
            LocalDate advanceDate,
            BigDecimal amount,
            String notes,
            SalaryAdvanceStatus status,
            UUID appliedPayrollRunId,
            BigDecimal appliedAmount,
            Instant appliedAt,
            Instant cancelledAt,
            UUID cancelledBy,
            String cancellationReason
    ) {
        return new SalaryAdvance(
                id,
                employeeId,
                advanceDate,
                amount,
                notes,
                status,
                appliedPayrollRunId,
                appliedAmount,
                appliedAt,
                cancelledAt,
                cancelledBy,
                cancellationReason
        );
    }

    public void markApplied(UUID payrollRunId, BigDecimal discountedAmount, Instant appliedAt) {
        if (this.status != SalaryAdvanceStatus.PENDING) {
            throw new InvalidSalaryAdvanceStateException(
                    "Solo se pueden aplicar adelantos salariales en estado PENDIENTE."
            );
        }
        Objects.requireNonNull(payrollRunId, "payrollRunId cannot be null");
        Objects.requireNonNull(discountedAmount, "discountedAmount cannot be null");
        Objects.requireNonNull(appliedAt, "appliedAt cannot be null");
        if (discountedAmount.compareTo(BigDecimal.ZERO) < 0 || discountedAmount.compareTo(this.amount) > 0) {
            throw new IllegalArgumentException("El monto descontado debe estar entre 0.00 y el monto del adelanto.");
        }

        this.status = SalaryAdvanceStatus.APPLIED;
        this.appliedPayrollRunId = payrollRunId;
        this.appliedAmount = discountedAmount.setScale(2, RoundingMode.HALF_UP);
        this.appliedAt = appliedAt;
    }

    public void cancel(UUID cancelledByUserId, String reason, Instant cancelledAt) {
        if (this.status == SalaryAdvanceStatus.APPLIED) {
            throw new InvalidSalaryAdvanceStateException(
                    "No se puede anular un adelanto salarial que ya fue descontado en una planilla finalizada."
            );
        }
        if (this.status == SalaryAdvanceStatus.CANCELLED) {
            throw new InvalidSalaryAdvanceStateException(
                    "El adelanto salarial ya se encuentra anulado."
            );
        }
        Objects.requireNonNull(cancelledByUserId, "cancelledByUserId cannot be null");
        Objects.requireNonNull(cancelledAt, "cancelledAt cannot be null");

        this.status = SalaryAdvanceStatus.CANCELLED;
        this.cancelledBy = cancelledByUserId;
        this.cancellationReason = normalizeOptionalText(reason, 300, "El motivo de anulación");
        this.cancelledAt = cancelledAt;
    }

    private static String normalizeOptionalText(String value, int maxLen, String label) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        if (trimmed.length() > maxLen) {
            throw new IllegalArgumentException(label + " no puede exceder los " + maxLen + " caracteres.");
        }
        return trimmed;
    }

    public SalaryAdvanceId getId() {
        return id;
    }

    public UUID getEmployeeId() {
        return employeeId;
    }

    public LocalDate getAdvanceDate() {
        return advanceDate;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getNotes() {
        return notes;
    }

    public SalaryAdvanceStatus getStatus() {
        return status;
    }

    public UUID getAppliedPayrollRunId() {
        return appliedPayrollRunId;
    }

    public BigDecimal getAppliedAmount() {
        return appliedAmount;
    }

    public Instant getAppliedAt() {
        return appliedAt;
    }

    public Instant getCancelledAt() {
        return cancelledAt;
    }

    public UUID getCancelledBy() {
        return cancelledBy;
    }

    public String getCancellationReason() {
        return cancellationReason;
    }
}
