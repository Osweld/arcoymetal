package com.arcoymetal.arcobackend.timeattendance.internal.application.port.in;

import com.arcoymetal.arcobackend.timeattendance.internal.application.command.ApproveAttendanceIncidentCommand;
import com.arcoymetal.arcobackend.timeattendance.internal.application.dto.AttendanceIncidentDetails;

public interface ApproveAttendanceIncidentUseCase {
    AttendanceIncidentDetails approve(ApproveAttendanceIncidentCommand command);
}
