package com.arcoymetal.arcobackend.timeattendance.internal.infrastructure.persistence.entity;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

import com.arcoymetal.arcobackend.shared.infrastructure.persistence.entity.AuditableEntity;
import com.arcoymetal.arcobackend.timeattendance.internal.domain.incident.IncidentStatus;
import com.arcoymetal.arcobackend.timeattendance.internal.domain.incident.IncidentType;
import com.arcoymetal.arcobackend.timeattendance.internal.domain.incident.IncidentUnit;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "attendance_incidents")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class AttendanceIncidentEntity extends AuditableEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "employee_id", nullable = false, updatable = false)
    private UUID employeeId;

    @Column(name = "incident_date", nullable = false)
    private LocalDate incidentDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "incident_type", nullable = false, length = 40)
    private IncidentType incidentType;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private IncidentStatus status;

    @Enumerated(EnumType.STRING)
    @Column(name = "unit", nullable = false, length = 20)
    private IncidentUnit unit;

    @Column(name = "quantity", nullable = false, precision = 6, scale = 2)
    private BigDecimal quantity;

    @Column(name = "start_time")
    private LocalTime startTime;

    @Column(name = "end_time")
    private LocalTime endTime;

    @Column(name = "ordinary_daytime_hours", nullable = false, precision = 5, scale = 2)
    private BigDecimal ordinaryDaytimeHours;

    @Column(name = "ordinary_nighttime_hours", nullable = false, precision = 5, scale = 2)
    private BigDecimal ordinaryNighttimeHours;

    @Column(name = "daytime_overtime_hours", nullable = false, precision = 5, scale = 2)
    private BigDecimal daytimeOvertimeHours;

    @Column(name = "nighttime_overtime_hours", nullable = false, precision = 5, scale = 2)
    private BigDecimal nighttimeOvertimeHours;

    @Column(name = "is_holiday", nullable = false)
    private boolean holiday;

    @Column(name = "is_weekly_rest_day", nullable = false)
    private boolean weeklyRestDay;

    @Column(name = "reference_document", length = 100)
    private String referenceDocument;

    @Column(name = "notes", length = 500)
    private String notes;

    @Column(name = "recorded_by_user_id", nullable = false, updatable = false)
    private UUID recordedByUserId;

    @Column(name = "reviewed_by_user_id")
    private UUID reviewedByUserId;

    @Column(name = "reviewed_at")
    private Instant reviewedAt;

    @Column(name = "rejection_reason", length = 500)
    private String rejectionReason;

    @Column(name = "cancellation_reason", length = 500)
    private String cancellationReason;
}
