package com.arcoymetal.arcobackend.timeattendance.internal.domain.incident;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.arcoymetal.arcobackend.timeattendance.internal.domain.exception.AttendanceIncidentConflictException;

class AttendanceConflictPolicyTest {

    private static final EmployeeId EMPLOYEE_ID = EmployeeId.of(UUID.randomUUID());
    private static final UUID ADMIN = UUID.randomUUID();
    private static final Instant NOW = Instant.parse("2026-03-10T15:00:00Z");
    private static final LocalDate WORKDAY = LocalDate.of(2026, 3, 10);

    @Test
    void shouldBlockOvertimeOrTardinessWhenFullDayAbsenceIncapacityOrVacationExists() {
        AttendanceIncident incapacity = AttendanceIncident.record(
                EMPLOYEE_ID, WORKDAY, IncidentType.MEDICAL_INCAPACITY, IncidentUnit.DAYS, new BigDecimal("1.0"),
                null, false, "ISSS-1", null, ADMIN, true, NOW
        );
        AttendanceIncident overtime = AttendanceIncident.record(
                EMPLOYEE_ID, WORKDAY, IncidentType.OVERTIME, null, null,
                new TimeRange(LocalTime.of(17, 0), LocalTime.of(19, 0)),
                false, null, null, ADMIN, true, NOW
        );
        AttendanceIncident tardiness = AttendanceIncident.record(
                EMPLOYEE_ID, WORKDAY, IncidentType.TARDINESS, IncidentUnit.MINUTES, new BigDecimal("20"),
                null, false, null, null, ADMIN, true, NOW
        );

        assertThrows(AttendanceIncidentConflictException.class,
                () -> AttendanceConflictPolicy.validateNoConflicts(overtime, List.of(incapacity)));
        assertThrows(AttendanceIncidentConflictException.class,
                () -> AttendanceConflictPolicy.validateNoConflicts(tardiness, List.of(incapacity)));
        assertThrows(AttendanceIncidentConflictException.class,
                () -> AttendanceConflictPolicy.validateNoConflicts(incapacity, List.of(overtime)));
    }

    @Test
    void shouldIgnoreRejectedOrCancelledIncidentsWhenCheckingConflicts() {
        AttendanceIncident rejectedVacation = AttendanceIncident.record(
                EMPLOYEE_ID, WORKDAY, IncidentType.VACATION, IncidentUnit.DAYS, new BigDecimal("1.0"),
                null, false, null, null, ADMIN, false, NOW
        );
        rejectedVacation.reject(ADMIN, "Reprogramada", NOW);

        AttendanceIncident overtime = AttendanceIncident.record(
                EMPLOYEE_ID, WORKDAY, IncidentType.OVERTIME, null, null,
                new TimeRange(LocalTime.of(17, 0), LocalTime.of(19, 0)),
                false, null, null, ADMIN, true, NOW
        );

        assertDoesNotThrow(() -> AttendanceConflictPolicy.validateNoConflicts(overtime, List.of(rejectedVacation)));
    }

    @Test
    void shouldRejectOverlappingTimeRangesButAllowNonOverlappingOnes() {
        AttendanceIncident first = AttendanceIncident.record(
                EMPLOYEE_ID, WORKDAY, IncidentType.OVERTIME, null, null,
                new TimeRange(LocalTime.of(17, 0), LocalTime.of(19, 0)),
                false, null, null, ADMIN, true, NOW
        );
        AttendanceIncident overlapping = AttendanceIncident.record(
                EMPLOYEE_ID, WORKDAY, IncidentType.OVERTIME, null, null,
                new TimeRange(LocalTime.of(18, 30), LocalTime.of(20, 0)),
                false, null, null, ADMIN, true, NOW
        );
        AttendanceIncident contiguous = AttendanceIncident.record(
                EMPLOYEE_ID, WORKDAY, IncidentType.OVERTIME, null, null,
                new TimeRange(LocalTime.of(19, 0), LocalTime.of(21, 0)),
                false, null, null, ADMIN, true, NOW
        );

        assertThrows(AttendanceIncidentConflictException.class,
                () -> AttendanceConflictPolicy.validateNoConflicts(overlapping, List.of(first)));
        assertDoesNotThrow(() -> AttendanceConflictPolicy.validateNoConflicts(contiguous, List.of(first)));
    }

    @Test
    void shouldRejectDayUnitsExceedingOneFullDay() {
        AttendanceIncident halfDayAbsence = AttendanceIncident.record(
                EMPLOYEE_ID, WORKDAY, IncidentType.UNJUSTIFIED_ABSENCE, IncidentUnit.DAYS, new BigDecimal("0.5"),
                null, false, null, null, ADMIN, true, NOW
        );
        AttendanceIncident halfDayLeave = AttendanceIncident.record(
                EMPLOYEE_ID, WORKDAY, IncidentType.PAID_LEAVE, IncidentUnit.DAYS, new BigDecimal("0.5"),
                null, false, null, null, ADMIN, true, NOW
        );
        AttendanceIncident thirdHalfDay = AttendanceIncident.record(
                EMPLOYEE_ID, WORKDAY, IncidentType.UNPAID_LEAVE, IncidentUnit.DAYS, new BigDecimal("0.5"),
                null, false, null, null, ADMIN, true, NOW
        );

        assertDoesNotThrow(() -> AttendanceConflictPolicy.validateNoConflicts(halfDayLeave, List.of(halfDayAbsence)));
        assertThrows(AttendanceIncidentConflictException.class,
                () -> AttendanceConflictPolicy.validateNoConflicts(thirdHalfDay, List.of(halfDayAbsence, halfDayLeave)));
    }
}
