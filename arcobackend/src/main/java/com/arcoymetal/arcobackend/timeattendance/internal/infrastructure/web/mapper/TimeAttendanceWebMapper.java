package com.arcoymetal.arcobackend.timeattendance.internal.infrastructure.web.mapper;

import org.springframework.stereotype.Component;

import com.arcoymetal.arcobackend.timeattendance.internal.application.dto.AttendanceIncidentDetails;
import com.arcoymetal.arcobackend.timeattendance.internal.application.dto.HolidayDetails;
import com.arcoymetal.arcobackend.timeattendance.internal.application.dto.PageResult;
import com.arcoymetal.arcobackend.timeattendance.internal.infrastructure.web.response.AttendanceIncidentPageResponse;
import com.arcoymetal.arcobackend.timeattendance.internal.infrastructure.web.response.AttendanceIncidentResponse;
import com.arcoymetal.arcobackend.timeattendance.internal.infrastructure.web.response.HolidayResponse;

@Component
public class TimeAttendanceWebMapper {

    public HolidayResponse toHolidayResponse(HolidayDetails details) {
        return new HolidayResponse(
                details.id(),
                details.holidayDate(),
                details.name(),
                details.description()
        );
    }

    public AttendanceIncidentResponse toIncidentResponse(AttendanceIncidentDetails details) {
        return new AttendanceIncidentResponse(
                details.id(),
                details.employeeId(),
                details.employeeFullName(),
                details.employeeDui(),
                details.incidentDate(),
                details.incidentType().name(),
                details.status().name(),
                details.unit().name(),
                details.quantity(),
                details.startTime(),
                details.endTime(),
                details.ordinaryDaytimeHours(),
                details.ordinaryNighttimeHours(),
                details.daytimeOvertimeHours(),
                details.nighttimeOvertimeHours(),
                details.holiday(),
                details.weeklyRestDay(),
                details.referenceDocument(),
                details.notes(),
                details.recordedByUserId(),
                details.reviewedByUserId(),
                details.reviewedAt(),
                details.rejectionReason(),
                details.cancellationReason()
        );
    }

    public AttendanceIncidentPageResponse toIncidentPageResponse(PageResult<AttendanceIncidentDetails> page) {
        return new AttendanceIncidentPageResponse(
                page.content().stream().map(this::toIncidentResponse).toList(),
                page.page(),
                page.size(),
                page.totalElements(),
                page.totalPages(),
                page.hasNext(),
                page.hasPrevious()
        );
    }
}
