package com.arcoymetal.arcobackend.timeattendance.internal.application.port.out;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.arcoymetal.arcobackend.timeattendance.internal.application.dto.PageResult;
import com.arcoymetal.arcobackend.timeattendance.internal.application.query.SearchAttendanceIncidentsQuery;
import com.arcoymetal.arcobackend.timeattendance.internal.domain.incident.AttendanceIncident;
import com.arcoymetal.arcobackend.timeattendance.internal.domain.incident.AttendanceIncidentId;

public interface AttendanceIncidentRepository {

    AttendanceIncident save(AttendanceIncident incident);

    Optional<AttendanceIncident> findById(AttendanceIncidentId id);

    List<AttendanceIncident> findByEmployeeIdAndDate(UUID employeeId, LocalDate incidentDate);

    boolean existsApprovedOnDate(LocalDate incidentDate);

    PageResult<AttendanceIncident> search(SearchAttendanceIncidentsQuery query);

    List<AttendanceIncident> findApprovedByEmployeeAndDateRange(UUID employeeId, LocalDate fromDate, LocalDate toDate);

    List<AttendanceIncident> findApprovedByDateRange(LocalDate fromDate, LocalDate toDate);
}
