package com.arcoymetal.arcobackend.timeattendance.internal.application.port.in;

import com.arcoymetal.arcobackend.timeattendance.internal.application.command.RecordAttendanceIncidentCommand;
import com.arcoymetal.arcobackend.timeattendance.internal.application.dto.AttendanceIncidentDetails;

public interface RecordAttendanceIncidentUseCase {
    AttendanceIncidentDetails record(RecordAttendanceIncidentCommand command);
}
