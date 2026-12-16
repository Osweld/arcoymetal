package com.arcoymetal.arcobackend.timeattendance.internal.infrastructure.api;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.arcoymetal.arcobackend.timeattendance.api.ApprovedAttendanceIncidentSnapshot;
import com.arcoymetal.arcobackend.timeattendance.api.ApprovedAttendanceProvider;
import com.arcoymetal.arcobackend.timeattendance.api.EmployeeAttendancePeriodSummary;
import com.arcoymetal.arcobackend.timeattendance.internal.application.port.out.AttendanceIncidentRepository;
import com.arcoymetal.arcobackend.timeattendance.internal.domain.incident.AttendanceIncident;
import com.arcoymetal.arcobackend.timeattendance.internal.domain.incident.IncidentUnit;
import com.arcoymetal.arcobackend.timeattendance.internal.domain.incident.WorkTimeBreakdown;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class ApprovedAttendanceProviderImpl implements ApprovedAttendanceProvider {

    private final AttendanceIncidentRepository incidentRepository;

    @Override
    @Transactional(readOnly = true)
    public List<ApprovedAttendanceIncidentSnapshot> findApprovedIncidents(
            UUID employeeId,
            LocalDate fromDate,
            LocalDate toDate
    ) {
        Objects.requireNonNull(employeeId, "employeeId cannot be null");
        validateDateRange(fromDate, toDate);

        return incidentRepository.findApprovedByEmployeeAndDateRange(employeeId, fromDate, toDate).stream()
                .map(ApprovedAttendanceProviderImpl::toSnapshot)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ApprovedAttendanceIncidentSnapshot> findApprovedIncidentsForRange(
            LocalDate fromDate,
            LocalDate toDate
    ) {
        validateDateRange(fromDate, toDate);

        return incidentRepository.findApprovedByDateRange(fromDate, toDate).stream()
                .map(ApprovedAttendanceProviderImpl::toSnapshot)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeAttendancePeriodSummary summarizeApprovedPeriod(
            UUID employeeId,
            LocalDate fromDate,
            LocalDate toDate
    ) {
        Objects.requireNonNull(employeeId, "employeeId cannot be null");
        validateDateRange(fromDate, toDate);

        List<AttendanceIncident> incidents = incidentRepository.findApprovedByEmployeeAndDateRange(
                employeeId, fromDate, toDate
        );
        return buildSummary(employeeId, fromDate, toDate, incidents);
    }

    @Override
    @Transactional(readOnly = true)
    public Map<UUID, EmployeeAttendancePeriodSummary> summarizeApprovedPeriodForAll(
            LocalDate fromDate,
            LocalDate toDate
    ) {
        validateDateRange(fromDate, toDate);

        List<AttendanceIncident> allIncidents = incidentRepository.findApprovedByDateRange(fromDate, toDate);
        if (allIncidents.isEmpty()) {
            return Map.of();
        }

        Map<UUID, List<AttendanceIncident>> grouped = allIncidents.stream()
                .collect(Collectors.groupingBy(
                        incident -> incident.getEmployeeId().value(),
                        LinkedHashMap::new,
                        Collectors.toList()
                ));

        Map<UUID, EmployeeAttendancePeriodSummary> summaries = new LinkedHashMap<>();
        for (Map.Entry<UUID, List<AttendanceIncident>> entry : grouped.entrySet()) {
            summaries.put(entry.getKey(), buildSummary(entry.getKey(), fromDate, toDate, entry.getValue()));
        }
        return Map.copyOf(summaries);
    }

    private static EmployeeAttendancePeriodSummary buildSummary(
            UUID employeeId,
            LocalDate fromDate,
            LocalDate toDate,
            List<AttendanceIncident> incidents
    ) {

        BigDecimal regularDaytimeOt = WorkTimeBreakdown.ZERO;
        BigDecimal regularNighttimeOt = WorkTimeBreakdown.ZERO;
        BigDecimal holidayOrdDay = WorkTimeBreakdown.ZERO;
        BigDecimal holidayOrdNight = WorkTimeBreakdown.ZERO;
        BigDecimal holidayDayOt = WorkTimeBreakdown.ZERO;
        BigDecimal holidayNightOt = WorkTimeBreakdown.ZERO;
        BigDecimal restDayOrdDay = WorkTimeBreakdown.ZERO;
        BigDecimal restDayOrdNight = WorkTimeBreakdown.ZERO;
        BigDecimal restDayDayOt = WorkTimeBreakdown.ZERO;
        BigDecimal restDayNightOt = WorkTimeBreakdown.ZERO;
        BigDecimal unjustifiedAbsenceDays = WorkTimeBreakdown.ZERO;
        BigDecimal tardinessMinutes = WorkTimeBreakdown.ZERO;
        BigDecimal paidLeaveHours = WorkTimeBreakdown.ZERO;
        BigDecimal paidLeaveDays = WorkTimeBreakdown.ZERO;
        BigDecimal unpaidLeaveHours = WorkTimeBreakdown.ZERO;
        BigDecimal unpaidLeaveDays = WorkTimeBreakdown.ZERO;
        BigDecimal medicalIncapacityDays = WorkTimeBreakdown.ZERO;
        BigDecimal vacationDays = WorkTimeBreakdown.ZERO;

        for (AttendanceIncident incident : incidents) {
            WorkTimeBreakdown b = incident.getBreakdown();
            switch (incident.getIncidentType()) {
                case OVERTIME, HOLIDAY_OR_REST_DAY_WORK -> {
                    if (b.holiday()) {
                        holidayOrdDay = holidayOrdDay.add(b.ordinaryDaytimeHours());
                        holidayOrdNight = holidayOrdNight.add(b.ordinaryNighttimeHours());
                        holidayDayOt = holidayDayOt.add(b.daytimeOvertimeHours());
                        holidayNightOt = holidayNightOt.add(b.nighttimeOvertimeHours());
                    } else if (b.weeklyRestDay()) {
                        restDayOrdDay = restDayOrdDay.add(b.ordinaryDaytimeHours());
                        restDayOrdNight = restDayOrdNight.add(b.ordinaryNighttimeHours());
                        restDayDayOt = restDayDayOt.add(b.daytimeOvertimeHours());
                        restDayNightOt = restDayNightOt.add(b.nighttimeOvertimeHours());
                    } else {
                        regularDaytimeOt = regularDaytimeOt.add(b.daytimeOvertimeHours());
                        regularNighttimeOt = regularNighttimeOt.add(b.nighttimeOvertimeHours());
                    }
                }
                case UNJUSTIFIED_ABSENCE -> unjustifiedAbsenceDays = unjustifiedAbsenceDays.add(incident.getQuantity());
                case TARDINESS -> tardinessMinutes = tardinessMinutes.add(incident.getQuantity());
                case PAID_LEAVE -> {
                    if (incident.getUnit() == IncidentUnit.HOURS) {
                        paidLeaveHours = paidLeaveHours.add(incident.getQuantity());
                    } else {
                        paidLeaveDays = paidLeaveDays.add(incident.getQuantity());
                    }
                }
                case UNPAID_LEAVE -> {
                    if (incident.getUnit() == IncidentUnit.HOURS) {
                        unpaidLeaveHours = unpaidLeaveHours.add(incident.getQuantity());
                    } else {
                        unpaidLeaveDays = unpaidLeaveDays.add(incident.getQuantity());
                    }
                }
                case MEDICAL_INCAPACITY -> medicalIncapacityDays = medicalIncapacityDays.add(incident.getQuantity());
                case VACATION -> vacationDays = vacationDays.add(incident.getQuantity());
            }
        }

        return new EmployeeAttendancePeriodSummary(
                employeeId,
                fromDate,
                toDate,
                regularDaytimeOt,
                regularNighttimeOt,
                holidayOrdDay,
                holidayOrdNight,
                holidayDayOt,
                holidayNightOt,
                restDayOrdDay,
                restDayOrdNight,
                restDayDayOt,
                restDayNightOt,
                unjustifiedAbsenceDays,
                tardinessMinutes,
                paidLeaveHours,
                paidLeaveDays,
                unpaidLeaveHours,
                unpaidLeaveDays,
                medicalIncapacityDays,
                vacationDays
        );
    }

    private static void validateDateRange(LocalDate fromDate, LocalDate toDate) {
        Objects.requireNonNull(fromDate, "fromDate cannot be null");
        Objects.requireNonNull(toDate, "toDate cannot be null");
        if (fromDate.isAfter(toDate)) {
            throw new IllegalArgumentException("fromDate cannot be after toDate");
        }
    }

    private static ApprovedAttendanceIncidentSnapshot toSnapshot(AttendanceIncident incident) {
        WorkTimeBreakdown b = incident.getBreakdown();
        return new ApprovedAttendanceIncidentSnapshot(
                incident.getId().value(),
                incident.getEmployeeId().value(),
                incident.getIncidentDate(),
                incident.getIncidentType().name(),
                incident.getUnit().name(),
                incident.getQuantity(),
                incident.getTimeRange() != null ? incident.getTimeRange().startTime() : null,
                incident.getTimeRange() != null ? incident.getTimeRange().endTime() : null,
                b.ordinaryDaytimeHours(),
                b.ordinaryNighttimeHours(),
                b.daytimeOvertimeHours(),
                b.nighttimeOvertimeHours(),
                b.holiday(),
                b.weeklyRestDay(),
                incident.getReferenceDocument()
        );
    }
}
