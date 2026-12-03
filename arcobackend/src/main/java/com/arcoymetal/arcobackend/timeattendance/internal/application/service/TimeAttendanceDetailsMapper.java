package com.arcoymetal.arcobackend.timeattendance.internal.application.service;

import java.util.Map;
import java.util.UUID;

import org.springframework.stereotype.Component;

import com.arcoymetal.arcobackend.employee.api.EmployeeBasicInfo;
import com.arcoymetal.arcobackend.timeattendance.internal.application.dto.AttendanceIncidentDetails;
import com.arcoymetal.arcobackend.timeattendance.internal.application.dto.HolidayDetails;
import com.arcoymetal.arcobackend.timeattendance.internal.domain.holiday.Holiday;
import com.arcoymetal.arcobackend.timeattendance.internal.domain.incident.AttendanceIncident;

@Component
public class TimeAttendanceDetailsMapper {

    public HolidayDetails toHolidayDetails(Holiday holiday) {
        return new HolidayDetails(
                holiday.getId().value(),
                holiday.getHolidayDate(),
                holiday.getName(),
                holiday.getDescription()
        );
    }

    public AttendanceIncidentDetails toIncidentDetails(
            AttendanceIncident incident,
            Map<UUID, EmployeeBasicInfo> employeeInfoById
    ) {
        EmployeeBasicInfo info = employeeInfoById.get(incident.getEmployeeId().value());
        return new AttendanceIncidentDetails(
                incident.getId().value(),
                incident.getEmployeeId().value(),
                info != null ? info.fullName() : null,
                info != null ? info.dui() : null,
                incident.getIncidentDate(),
                incident.getIncidentType(),
                incident.getStatus(),
                incident.getUnit(),
                incident.getQuantity(),
                incident.getTimeRange() != null ? incident.getTimeRange().startTime() : null,
                incident.getTimeRange() != null ? incident.getTimeRange().endTime() : null,
                incident.getBreakdown().ordinaryDaytimeHours(),
                incident.getBreakdown().ordinaryNighttimeHours(),
                incident.getBreakdown().daytimeOvertimeHours(),
                incident.getBreakdown().nighttimeOvertimeHours(),
                incident.getBreakdown().holiday(),
                incident.getBreakdown().weeklyRestDay(),
                incident.getReferenceDocument(),
                incident.getNotes(),
                incident.getRecordedByUserId(),
                incident.getReviewedByUserId(),
                incident.getReviewedAt(),
                incident.getRejectionReason(),
                incident.getCancellationReason()
        );
    }
}
