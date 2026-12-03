package com.arcoymetal.arcobackend.timeattendance.internal.domain.incident;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.arcoymetal.arcobackend.timeattendance.internal.domain.exception.AttendanceIncidentAccessDeniedException;
import com.arcoymetal.arcobackend.timeattendance.internal.domain.exception.InvalidAttendanceIncidentStateException;

class AttendanceIncidentTest {

    private static final EmployeeId EMPLOYEE_ID = EmployeeId.of(UUID.randomUUID());
    private static final UUID MANAGER_A = UUID.randomUUID();
    private static final UUID MANAGER_B = UUID.randomUUID();
    private static final UUID ADMIN = UUID.randomUUID();
    private static final Instant NOW = Instant.parse("2026-03-10T15:00:00Z");
    private static final LocalDate WORKDAY = LocalDate.of(2026, 3, 10);

    @Test
    void shouldRecordPendingWhenManagerAndAutoApproveWhenAdmin() {
        AttendanceIncident managerIncident = AttendanceIncident.record(
                EMPLOYEE_ID, WORKDAY, IncidentType.OVERTIME, null, null,
                new TimeRange(LocalTime.of(17, 0), LocalTime.of(20, 0)),
                false, null, "Montaje urgente", MANAGER_A, false, NOW
        );

        assertEquals(IncidentStatus.PENDING, managerIncident.getStatus());
        assertEquals(IncidentUnit.HOURS, managerIncident.getUnit());
        assertEquals(new BigDecimal("3.00"), managerIncident.getQuantity());
        assertNull(managerIncident.getReviewedByUserId());

        AttendanceIncident adminIncident = AttendanceIncident.record(
                EMPLOYEE_ID, WORKDAY, IncidentType.MEDICAL_INCAPACITY, IncidentUnit.DAYS, new BigDecimal("1.0"),
                null, false, "ISSS-2026-00412", "Reposo médico", ADMIN, true, NOW
        );

        assertEquals(IncidentStatus.APPROVED, adminIncident.getStatus());
        assertEquals(ADMIN, adminIncident.getReviewedByUserId());
        assertEquals("ISSS-2026-00412", adminIncident.getReferenceDocument());
        assertTrue(adminIncident.isFullDayBlocking());
    }

    @Test
    void shouldValidateAllIncidentTypesUnitsAndRanges() {
        // Tardiness valid 1..480
        AttendanceIncident tardiness = AttendanceIncident.record(
                EMPLOYEE_ID, WORKDAY, IncidentType.TARDINESS, IncidentUnit.MINUTES, new BigDecimal("25"),
                null, false, null, null, ADMIN, true, NOW
        );
        assertEquals(new BigDecimal("25.00"), tardiness.getQuantity());

        assertThrows(IllegalArgumentException.class, () -> AttendanceIncident.record(
                EMPLOYEE_ID, WORKDAY, IncidentType.TARDINESS, IncidentUnit.MINUTES, new BigDecimal("0"),
                null, false, null, null, ADMIN, true, NOW
        ));
        assertThrows(IllegalArgumentException.class, () -> AttendanceIncident.record(
                EMPLOYEE_ID, WORKDAY, IncidentType.TARDINESS, IncidentUnit.MINUTES, new BigDecimal("481"),
                null, false, null, null, ADMIN, true, NOW
        ));
        assertThrows(IllegalArgumentException.class, () -> AttendanceIncident.record(
                EMPLOYEE_ID, WORKDAY, IncidentType.TARDINESS, IncidentUnit.MINUTES, new BigDecimal("12.5"),
                null, false, null, null, ADMIN, true, NOW
        ));

        // Unjustified absence only 0.5 or 1.0
        assertThrows(IllegalArgumentException.class, () -> AttendanceIncident.record(
                EMPLOYEE_ID, WORKDAY, IncidentType.UNJUSTIFIED_ABSENCE, IncidentUnit.DAYS, new BigDecimal("0.75"),
                null, false, null, null, ADMIN, true, NOW
        ));

        // Paid leave in hours (0, 8]
        AttendanceIncident leaveHours = AttendanceIncident.record(
                EMPLOYEE_ID, WORKDAY, IncidentType.PAID_LEAVE, IncidentUnit.HOURS, new BigDecimal("3.5"),
                null, false, null, "Cita médica", ADMIN, true, NOW
        );
        assertEquals(IncidentUnit.HOURS, leaveHours.getUnit());
        assertEquals(new BigDecimal("3.50"), leaveHours.getQuantity());

        assertThrows(IllegalArgumentException.class, () -> AttendanceIncident.record(
                EMPLOYEE_ID, WORKDAY, IncidentType.UNPAID_LEAVE, IncidentUnit.HOURS, new BigDecimal("8.5"),
                null, false, null, null, ADMIN, true, NOW
        ));

        // Reference document only allowed for MEDICAL_INCAPACITY
        assertThrows(IllegalArgumentException.class, () -> AttendanceIncident.record(
                EMPLOYEE_ID, WORKDAY, IncidentType.VACATION, IncidentUnit.DAYS, new BigDecimal("1.0"),
                null, false, "REF-123", null, ADMIN, true, NOW
        ));
    }

    @Test
    void shouldEnforceManagerOwnershipAndPendingStateForEditAndCancel() {
        AttendanceIncident incident = AttendanceIncident.record(
                EMPLOYEE_ID, WORKDAY, IncidentType.TARDINESS, IncidentUnit.MINUTES, new BigDecimal("15"),
                null, false, null, null, MANAGER_A, false, NOW
        );

        // Otro manager no puede editar ni anular
        assertThrows(AttendanceIncidentAccessDeniedException.class, () ->
                incident.update(WORKDAY, IncidentType.TARDINESS, IncidentUnit.MINUTES, new BigDecimal("20"),
                        null, false, null, null, MANAGER_B, false)
        );
        assertThrows(AttendanceIncidentAccessDeniedException.class, () ->
                incident.cancel(MANAGER_B, false, "Error")
        );

        // El mismo manager sí puede editar mientras está PENDING
        incident.update(WORKDAY, IncidentType.TARDINESS, IncidentUnit.MINUTES, new BigDecimal("30"),
                null, false, null, "Ajustado", MANAGER_A, false);
        assertEquals(new BigDecimal("30.00"), incident.getQuantity());

        // Una vez aprobado por admin, el manager ya no puede editar ni anular
        incident.approve(ADMIN, NOW.plusSeconds(60));
        assertEquals(IncidentStatus.APPROVED, incident.getStatus());

        assertThrows(AttendanceIncidentAccessDeniedException.class, () ->
                incident.update(WORKDAY, IncidentType.TARDINESS, IncidentUnit.MINUTES, new BigDecimal("40"),
                        null, false, null, null, MANAGER_A, false)
        );
        assertThrows(AttendanceIncidentAccessDeniedException.class, () ->
                incident.cancel(MANAGER_A, false, "Ya no aplica")
        );

        // El admin sí puede anular una novedad aprobada
        incident.cancel(ADMIN, true, "Corrección administrativa");
        assertEquals(IncidentStatus.CANCELLED, incident.getStatus());
    }

    @Test
    void shouldRequireReasonWhenRejectingAndPreventReApprovingRejectedIncident() {
        AttendanceIncident incident = AttendanceIncident.record(
                EMPLOYEE_ID, WORKDAY, IncidentType.UNJUSTIFIED_ABSENCE, IncidentUnit.DAYS, new BigDecimal("0.5"),
                null, false, null, null, MANAGER_A, false, NOW
        );

        assertThrows(IllegalArgumentException.class, () -> incident.reject(ADMIN, "   ", NOW));

        incident.reject(ADMIN, "El empleado sí marcó asistencia", NOW);
        assertEquals(IncidentStatus.REJECTED, incident.getStatus());
        assertEquals("El empleado sí marcó asistencia", incident.getRejectionReason());

        assertThrows(InvalidAttendanceIncidentStateException.class, () -> incident.approve(ADMIN, NOW));
    }
}
