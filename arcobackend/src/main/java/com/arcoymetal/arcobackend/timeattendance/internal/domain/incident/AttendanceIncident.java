package com.arcoymetal.arcobackend.timeattendance.internal.domain.incident;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

import com.arcoymetal.arcobackend.timeattendance.internal.domain.exception.AttendanceIncidentAccessDeniedException;
import com.arcoymetal.arcobackend.timeattendance.internal.domain.exception.InvalidAttendanceIncidentStateException;

public class AttendanceIncident {

    private static final BigDecimal HALF_DAY = new BigDecimal("0.50");
    private static final BigDecimal ONE_DAY = new BigDecimal("1.00");
    private static final BigDecimal MIN_TARDINESS_MINUTES = new BigDecimal("1.00");
    private static final BigDecimal MAX_TARDINESS_MINUTES = new BigDecimal("480.00");
    private static final BigDecimal MAX_LEAVE_HOURS = new BigDecimal("8.00");
    private static final int MAX_REFERENCE_LENGTH = 100;
    private static final int MAX_TEXT_LENGTH = 500;

    private final AttendanceIncidentId id;
    private final EmployeeId employeeId;
    private LocalDate incidentDate;
    private IncidentType incidentType;
    private IncidentStatus status;
    private IncidentUnit unit;
    private BigDecimal quantity;
    private TimeRange timeRange;
    private WorkTimeBreakdown breakdown;
    private String referenceDocument;
    private String notes;
    private final UUID recordedByUserId;
    private UUID reviewedByUserId;
    private Instant reviewedAt;
    private String rejectionReason;
    private String cancellationReason;

    private AttendanceIncident(
            AttendanceIncidentId id,
            EmployeeId employeeId,
            LocalDate incidentDate,
            IncidentType incidentType,
            IncidentStatus status,
            IncidentUnit unit,
            BigDecimal quantity,
            TimeRange timeRange,
            WorkTimeBreakdown breakdown,
            String referenceDocument,
            String notes,
            UUID recordedByUserId,
            UUID reviewedByUserId,
            Instant reviewedAt,
            String rejectionReason,
            String cancellationReason
    ) {
        this.id = Objects.requireNonNull(id, "El identificador de la novedad es obligatorio.");
        this.employeeId = Objects.requireNonNull(employeeId, "El identificador del empleado es obligatorio.");
        this.incidentDate = Objects.requireNonNull(incidentDate, "La fecha de la novedad es obligatoria.");
        this.incidentType = Objects.requireNonNull(incidentType, "El tipo de novedad es obligatorio.");
        this.status = Objects.requireNonNull(status, "El estado de la novedad es obligatorio.");
        this.unit = Objects.requireNonNull(unit, "La unidad de medida es obligatoria.");
        this.quantity = Objects.requireNonNull(quantity, "La cantidad es obligatoria.").setScale(2, RoundingMode.HALF_UP);
        this.timeRange = timeRange;
        this.breakdown = Objects.requireNonNull(breakdown, "El desglose horario es obligatorio.");
        this.referenceDocument = referenceDocument;
        this.notes = notes;
        this.recordedByUserId = Objects.requireNonNull(recordedByUserId, "El usuario registrador es obligatorio.");
        this.reviewedByUserId = reviewedByUserId;
        this.reviewedAt = reviewedAt;
        this.rejectionReason = rejectionReason;
        this.cancellationReason = cancellationReason;
    }

    public static AttendanceIncident record(
            EmployeeId employeeId,
            LocalDate incidentDate,
            IncidentType incidentType,
            IncidentUnit requestedUnit,
            BigDecimal requestedQuantity,
            TimeRange timeRange,
            boolean isHoliday,
            String referenceDocument,
            String notes,
            UUID actorUserId,
            boolean autoApprove,
            Instant recordedAt
    ) {
        Objects.requireNonNull(employeeId, "El empleado es obligatorio.");
        Objects.requireNonNull(incidentDate, "La fecha de la novedad es obligatoria.");
        Objects.requireNonNull(incidentType, "El tipo de novedad es obligatorio.");
        Objects.requireNonNull(actorUserId, "El usuario autenticado es obligatorio.");
        Objects.requireNonNull(recordedAt, "La marca de tiempo es obligatoria.");

        ValidatedMeasurement measurement = validateAndComputeMeasurement(
                incidentType,
                incidentDate,
                requestedUnit,
                requestedQuantity,
                timeRange,
                isHoliday
        );

        String normalizedRef = normalizeReferenceDocument(incidentType, referenceDocument);
        String normalizedNotes = normalizeOptionalText(notes, "Las observaciones");

        IncidentStatus initialStatus = autoApprove ? IncidentStatus.APPROVED : IncidentStatus.PENDING;
        UUID reviewer = autoApprove ? actorUserId : null;
        Instant reviewTime = autoApprove ? recordedAt : null;

        return new AttendanceIncident(
                AttendanceIncidentId.generate(),
                employeeId,
                incidentDate,
                incidentType,
                initialStatus,
                measurement.unit(),
                measurement.quantity(),
                measurement.timeRange(),
                measurement.breakdown(),
                normalizedRef,
                normalizedNotes,
                actorUserId,
                reviewer,
                reviewTime,
                null,
                null
        );
    }

    public static AttendanceIncident reconstitute(
            AttendanceIncidentId id,
            EmployeeId employeeId,
            LocalDate incidentDate,
            IncidentType incidentType,
            IncidentStatus status,
            IncidentUnit unit,
            BigDecimal quantity,
            TimeRange timeRange,
            WorkTimeBreakdown breakdown,
            String referenceDocument,
            String notes,
            UUID recordedByUserId,
            UUID reviewedByUserId,
            Instant reviewedAt,
            String rejectionReason,
            String cancellationReason
    ) {
        return new AttendanceIncident(
                id,
                employeeId,
                incidentDate,
                incidentType,
                status,
                unit,
                quantity,
                timeRange,
                breakdown,
                referenceDocument,
                notes,
                recordedByUserId,
                reviewedByUserId,
                reviewedAt,
                rejectionReason,
                cancellationReason
        );
    }

    public void update(
            LocalDate newIncidentDate,
            IncidentType newIncidentType,
            IncidentUnit requestedUnit,
            BigDecimal requestedQuantity,
            TimeRange newTimeRange,
            boolean isHoliday,
            String referenceDocument,
            String notes,
            UUID actorUserId,
            boolean actorIsAdmin
    ) {
        Objects.requireNonNull(actorUserId, "El usuario autenticado es obligatorio.");
        enforceEditOrCancelPermission(actorUserId, actorIsAdmin, "editar");

        ValidatedMeasurement measurement = validateAndComputeMeasurement(
                newIncidentType,
                newIncidentDate,
                requestedUnit,
                requestedQuantity,
                newTimeRange,
                isHoliday
        );

        this.incidentDate = newIncidentDate;
        this.incidentType = newIncidentType;
        this.unit = measurement.unit();
        this.quantity = measurement.quantity();
        this.timeRange = measurement.timeRange();
        this.breakdown = measurement.breakdown();
        this.referenceDocument = normalizeReferenceDocument(newIncidentType, referenceDocument);
        this.notes = normalizeOptionalText(notes, "Las observaciones");
    }

    public void approve(UUID adminUserId, Instant approvedAt) {
        Objects.requireNonNull(adminUserId, "El administrador aprobador es obligatorio.");
        Objects.requireNonNull(approvedAt, "La fecha de aprobación es obligatoria.");

        if (this.status != IncidentStatus.PENDING) {
            throw new InvalidAttendanceIncidentStateException(
                    "Solo se pueden aprobar novedades en estado PENDING. Estado actual: " + this.status
            );
        }

        this.status = IncidentStatus.APPROVED;
        this.reviewedByUserId = adminUserId;
        this.reviewedAt = approvedAt;
        this.rejectionReason = null;
    }

    public void reject(UUID adminUserId, String reason, Instant rejectedAt) {
        Objects.requireNonNull(adminUserId, "El administrador que rechaza es obligatorio.");
        Objects.requireNonNull(rejectedAt, "La fecha de rechazo es obligatoria.");

        if (this.status != IncidentStatus.PENDING) {
            throw new InvalidAttendanceIncidentStateException(
                    "Solo se pueden rechazar novedades en estado PENDING. Estado actual: " + this.status
            );
        }

        String normalizedReason = normalizeRequiredText(reason, "El motivo de rechazo");
        this.status = IncidentStatus.REJECTED;
        this.reviewedByUserId = adminUserId;
        this.reviewedAt = rejectedAt;
        this.rejectionReason = normalizedReason;
    }

    public void cancel(UUID actorUserId, boolean actorIsAdmin, String reason) {
        Objects.requireNonNull(actorUserId, "El usuario autenticado es obligatorio.");
        enforceEditOrCancelPermission(actorUserId, actorIsAdmin, "anular");

        this.status = IncidentStatus.CANCELLED;
        this.cancellationReason = normalizeOptionalText(reason, "El motivo de anulación");
    }

    public boolean isFullDayBlocking() {
        return switch (incidentType) {
            case MEDICAL_INCAPACITY, VACATION -> true;
            case UNJUSTIFIED_ABSENCE, PAID_LEAVE, UNPAID_LEAVE ->
                    unit == IncidentUnit.DAYS && quantity.compareTo(ONE_DAY) == 0;
            case OVERTIME, HOLIDAY_OR_REST_DAY_WORK, TARDINESS -> false;
        };
    }

    private void enforceEditOrCancelPermission(UUID actorUserId, boolean actorIsAdmin, String actionVerb) {
        if (this.status == IncidentStatus.REJECTED || this.status == IncidentStatus.CANCELLED) {
            throw new InvalidAttendanceIncidentStateException(
                    "No se puede " + actionVerb + " una novedad en estado " + this.status + "."
            );
        }

        if (!actorIsAdmin) {
            if (!this.recordedByUserId.equals(actorUserId)) {
                throw new AttendanceIncidentAccessDeniedException(
                        "Un gerente solo puede " + actionVerb + " sus propios registros de novedades."
                );
            }
            if (this.status != IncidentStatus.PENDING) {
                throw new AttendanceIncidentAccessDeniedException(
                        "Un gerente solo puede " + actionVerb + " novedades mientras estén en estado PENDING."
                );
            }
        }
    }

    private static ValidatedMeasurement validateAndComputeMeasurement(
            IncidentType type,
            LocalDate incidentDate,
            IncidentUnit requestedUnit,
            BigDecimal requestedQuantity,
            TimeRange timeRange,
            boolean isHoliday
    ) {
        if (type.requiresTimeRange()) {
            if (timeRange == null) {
                throw new IllegalArgumentException(
                        "Debe indicar hora de inicio y hora de fin para " + type + "."
                );
            }
            WorkTimeBreakdown breakdown = WorkTimeBreakdownCalculator.calculate(
                    type, incidentDate, timeRange, isHoliday
            );
            return new ValidatedMeasurement(IncidentUnit.HOURS, breakdown.totalHours(), timeRange, breakdown);
        }

        if (timeRange != null) {
            throw new IllegalArgumentException(
                    "El tipo de novedad " + type + " no admite rango horario (startTime/endTime)."
            );
        }

        WorkTimeBreakdown breakdown = WorkTimeBreakdownCalculator.calculate(type, incidentDate, null, isHoliday);

        return switch (type) {
            case UNJUSTIFIED_ABSENCE -> {
                BigDecimal qty = requireHalfOrFullDay(requestedUnit, requestedQuantity, "Ausencia injustificada");
                yield new ValidatedMeasurement(IncidentUnit.DAYS, qty, null, breakdown);
            }
            case TARDINESS -> {
                if (requestedUnit != null && requestedUnit != IncidentUnit.MINUTES) {
                    throw new IllegalArgumentException("La tardanza debe registrarse en minutos (MINUTES).");
                }
                if (requestedQuantity == null) {
                    throw new IllegalArgumentException("Debe indicar los minutos de tardanza.");
                }
                BigDecimal scaled = requestedQuantity.setScale(2, RoundingMode.UNNECESSARY);
                if (scaled.stripTrailingZeros().scale() > 0
                        || scaled.compareTo(MIN_TARDINESS_MINUTES) < 0
                        || scaled.compareTo(MAX_TARDINESS_MINUTES) > 0) {
                    throw new IllegalArgumentException(
                            "La tardanza debe ser un número entero entre 1 y 480 minutos."
                    );
                }
                yield new ValidatedMeasurement(IncidentUnit.MINUTES, scaled, null, breakdown);
            }
            case PAID_LEAVE, UNPAID_LEAVE -> {
                if (requestedUnit == null) {
                    throw new IllegalArgumentException("Debe indicar la unidad (HOURS o DAYS) para el permiso.");
                }
                if (requestedUnit == IncidentUnit.DAYS) {
                    BigDecimal qty = requireHalfOrFullDay(IncidentUnit.DAYS, requestedQuantity, "El permiso");
                    yield new ValidatedMeasurement(IncidentUnit.DAYS, qty, null, breakdown);
                }
                if (requestedUnit == IncidentUnit.HOURS) {
                    if (requestedQuantity == null) {
                        throw new IllegalArgumentException("Debe indicar la cantidad de horas del permiso.");
                    }
                    BigDecimal scaled = requestedQuantity.setScale(2, RoundingMode.HALF_UP);
                    if (scaled.compareTo(BigDecimal.ZERO) <= 0 || scaled.compareTo(MAX_LEAVE_HOURS) > 0) {
                        throw new IllegalArgumentException(
                                "El permiso en horas debe ser mayor a 0.00 y como máximo 8.00 horas."
                        );
                    }
                    yield new ValidatedMeasurement(IncidentUnit.HOURS, scaled, null, breakdown);
                }
                throw new IllegalArgumentException("Los permisos solo admiten unidad HOURS o DAYS.");
            }
            case MEDICAL_INCAPACITY -> {
                validateFullDayOnly(requestedUnit, requestedQuantity, "La incapacidad médica");
                yield new ValidatedMeasurement(IncidentUnit.DAYS, ONE_DAY, null, breakdown);
            }
            case VACATION -> {
                validateFullDayOnly(requestedUnit, requestedQuantity, "La vacación anual");
                yield new ValidatedMeasurement(IncidentUnit.DAYS, ONE_DAY, null, breakdown);
            }
            default -> throw new IllegalStateException("Tipo de novedad no soportado: " + type);
        };
    }

    private static BigDecimal requireHalfOrFullDay(
            IncidentUnit requestedUnit,
            BigDecimal requestedQuantity,
            String label
    ) {
        if (requestedUnit != null && requestedUnit != IncidentUnit.DAYS) {
            throw new IllegalArgumentException(label + " debe registrarse en días (DAYS).");
        }
        if (requestedQuantity == null) {
            throw new IllegalArgumentException(label + " requiere indicar 0.5 o 1.0 días.");
        }
        BigDecimal scaled = requestedQuantity.setScale(2, RoundingMode.HALF_UP);
        if (scaled.compareTo(HALF_DAY) != 0 && scaled.compareTo(ONE_DAY) != 0) {
            throw new IllegalArgumentException(label + " solo admite 0.5 o 1.0 días.");
        }
        return scaled;
    }

    private static void validateFullDayOnly(
            IncidentUnit requestedUnit,
            BigDecimal requestedQuantity,
            String label
    ) {
        if (requestedUnit != null && requestedUnit != IncidentUnit.DAYS) {
            throw new IllegalArgumentException(label + " debe registrarse en días (DAYS).");
        }
        if (requestedQuantity != null && requestedQuantity.setScale(2, RoundingMode.HALF_UP).compareTo(ONE_DAY) != 0) {
            throw new IllegalArgumentException(label + " debe registrarse como 1.0 día por fecha.");
        }
    }

    private static String normalizeReferenceDocument(IncidentType type, String rawReference) {
        if (rawReference == null || rawReference.isBlank()) {
            return null;
        }
        if (type != IncidentType.MEDICAL_INCAPACITY) {
            throw new IllegalArgumentException(
                    "El número de constancia solo aplica para incapacidades médicas (MEDICAL_INCAPACITY)."
            );
        }
        String trimmed = rawReference.trim();
        if (trimmed.length() > MAX_REFERENCE_LENGTH) {
            throw new IllegalArgumentException(
                    "La referencia de constancia no puede exceder " + MAX_REFERENCE_LENGTH + " caracteres."
            );
        }
        return trimmed;
    }

    private static String normalizeOptionalText(String rawText, String fieldLabel) {
        if (rawText == null || rawText.isBlank()) {
            return null;
        }
        String trimmed = rawText.trim();
        if (trimmed.length() > MAX_TEXT_LENGTH) {
            throw new IllegalArgumentException(fieldLabel + " no puede exceder " + MAX_TEXT_LENGTH + " caracteres.");
        }
        return trimmed;
    }

    private static String normalizeRequiredText(String rawText, String fieldLabel) {
        if (rawText == null || rawText.isBlank()) {
            throw new IllegalArgumentException(fieldLabel + " es obligatorio.");
        }
        return normalizeOptionalText(rawText, fieldLabel);
    }

    private record ValidatedMeasurement(
            IncidentUnit unit,
            BigDecimal quantity,
            TimeRange timeRange,
            WorkTimeBreakdown breakdown
    ) {
    }

    public AttendanceIncidentId getId() {
        return id;
    }

    public EmployeeId getEmployeeId() {
        return employeeId;
    }

    public LocalDate getIncidentDate() {
        return incidentDate;
    }

    public IncidentType getIncidentType() {
        return incidentType;
    }

    public IncidentStatus getStatus() {
        return status;
    }

    public IncidentUnit getUnit() {
        return unit;
    }

    public BigDecimal getQuantity() {
        return quantity;
    }

    public TimeRange getTimeRange() {
        return timeRange;
    }

    public WorkTimeBreakdown getBreakdown() {
        return breakdown;
    }

    public String getReferenceDocument() {
        return referenceDocument;
    }

    public String getNotes() {
        return notes;
    }

    public UUID getRecordedByUserId() {
        return recordedByUserId;
    }

    public UUID getReviewedByUserId() {
        return reviewedByUserId;
    }

    public Instant getReviewedAt() {
        return reviewedAt;
    }

    public String getRejectionReason() {
        return rejectionReason;
    }

    public String getCancellationReason() {
        return cancellationReason;
    }
}
