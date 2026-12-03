package com.arcoymetal.arcobackend.timeattendance.internal.application.port.in;

import com.arcoymetal.arcobackend.timeattendance.internal.application.command.UpdateAttendanceIncidentCommand;
import com.arcoymetal.arcobackend.timeattendance.internal.application.dto.AttendanceIncidentDetails;

public interface UpdateAttendanceIncidentUseCase {
    AttendanceIncidentDetails update(UpdateAttendanceIncidentCommand command);
}
