package com.arcoymetal.arcobackend.timeattendance.internal.application.port.in;

import com.arcoymetal.arcobackend.timeattendance.internal.application.command.CancelAttendanceIncidentCommand;
import com.arcoymetal.arcobackend.timeattendance.internal.application.dto.AttendanceIncidentDetails;

public interface CancelAttendanceIncidentUseCase {
    AttendanceIncidentDetails cancel(CancelAttendanceIncidentCommand command);
}
