package com.arcoymetal.arcobackend.timeattendance.internal.infrastructure.persistence.mapper;

import java.math.BigDecimal;

import org.springframework.stereotype.Component;

import com.arcoymetal.arcobackend.timeattendance.internal.domain.incident.AttendanceIncident;
import com.arcoymetal.arcobackend.timeattendance.internal.domain.incident.AttendanceIncidentId;
import com.arcoymetal.arcobackend.timeattendance.internal.domain.incident.EmployeeId;
import com.arcoymetal.arcobackend.timeattendance.internal.domain.incident.TimeRange;
import com.arcoymetal.arcobackend.timeattendance.internal.domain.incident.WorkTimeBreakdown;
import com.arcoymetal.arcobackend.timeattendance.internal.infrastructure.persistence.entity.AttendanceIncidentEntity;

@Component
public class AttendanceIncidentPersistenceMapper {

    public AttendanceIncidentEntity toEntity(AttendanceIncident incident) {
        WorkTimeBreakdown b = incident.getBreakdown();
        return new AttendanceIncidentEntity(
                incident.getId().value(),
                incident.getEmployeeId().value(),
                incident.getIncidentDate(),
                incident.getIncidentType(),
                incident.getStatus(),
                incident.getUnit(),
                incident.getQuantity(),
                incident.getTimeRange() != null ? incident.getTimeRange().startTime() : null,
                incident.getTimeRange() != null ? incident.getTimeRange().endTime() : null,
                b.ordinaryDaytimeHours(),
                b.ordinaryNighttimeHours(),
                b.daytimeOvertimeHours(),
                b.nighttimeOvertimeHours(),
                b.holiday(),
                b.weeklyRestDay(),
                incident.getReferenceDocument(),
                incident.getNotes(),
                incident.getRecordedByUserId(),
                incident.getReviewedByUserId(),
                incident.getReviewedAt(),
                incident.getRejectionReason(),
                incident.getCancellationReason()
        );
    }

    public AttendanceIncident toDomain(AttendanceIncidentEntity entity) {
        TimeRange timeRange = (entity.getStartTime() != null && entity.getEndTime() != null)
                ? new TimeRange(entity.getStartTime(), entity.getEndTime())
                : null;

        BigDecimal totalHours = entity.getOrdinaryDaytimeHours()
                .add(entity.getOrdinaryNighttimeHours())
                .add(entity.getDaytimeOvertimeHours())
                .add(entity.getNighttimeOvertimeHours());

        WorkTimeBreakdown breakdown = new WorkTimeBreakdown(
                totalHours,
                entity.getOrdinaryDaytimeHours(),
                entity.getOrdinaryNighttimeHours(),
                entity.getDaytimeOvertimeHours(),
                entity.getNighttimeOvertimeHours(),
                entity.isHoliday(),
                entity.isWeeklyRestDay()
        );

        return AttendanceIncident.reconstitute(
                AttendanceIncidentId.of(entity.getId()),
                EmployeeId.of(entity.getEmployeeId()),
                entity.getIncidentDate(),
                entity.getIncidentType(),
                entity.getStatus(),
                entity.getUnit(),
                entity.getQuantity(),
                timeRange,
                breakdown,
                entity.getReferenceDocument(),
                entity.getNotes(),
                entity.getRecordedByUserId(),
                entity.getReviewedByUserId(),
                entity.getReviewedAt(),
                entity.getRejectionReason(),
                entity.getCancellationReason()
        );
    }
}
