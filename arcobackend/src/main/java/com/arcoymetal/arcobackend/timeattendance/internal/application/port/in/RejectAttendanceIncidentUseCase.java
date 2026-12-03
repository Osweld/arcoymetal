package com.arcoymetal.arcobackend.timeattendance.internal.application.port.in;

import com.arcoymetal.arcobackend.timeattendance.internal.application.command.RejectAttendanceIncidentCommand;
import com.arcoymetal.arcobackend.timeattendance.internal.application.dto.AttendanceIncidentDetails;

public interface RejectAttendanceIncidentUseCase {
    AttendanceIncidentDetails reject(RejectAttendanceIncidentCommand command);
}
