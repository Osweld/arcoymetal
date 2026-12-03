package com.arcoymetal.arcobackend.timeattendance.internal.application.port.in;

import java.util.UUID;

import com.arcoymetal.arcobackend.timeattendance.internal.application.dto.AttendanceIncidentDetails;

public interface GetAttendanceIncidentUseCase {
    AttendanceIncidentDetails getById(UUID incidentId);
}
