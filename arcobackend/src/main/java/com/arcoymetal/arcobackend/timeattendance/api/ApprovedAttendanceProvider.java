package com.arcoymetal.arcobackend.timeattendance.api;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface ApprovedAttendanceProvider {

    List<ApprovedAttendanceIncidentSnapshot> findApprovedIncidents(
            UUID employeeId,
            LocalDate fromDate,
            LocalDate toDate
    );

    List<ApprovedAttendanceIncidentSnapshot> findApprovedIncidentsForRange(
            LocalDate fromDate,
            LocalDate toDate
    );

    EmployeeAttendancePeriodSummary summarizeApprovedPeriod(
            UUID employeeId,
            LocalDate fromDate,
            LocalDate toDate
    );

    Map<UUID, EmployeeAttendancePeriodSummary> summarizeApprovedPeriodForAll(
            LocalDate fromDate,
            LocalDate toDate
    );
}
