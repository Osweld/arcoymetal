package com.arcoymetal.arcobackend.timeattendance.internal.application.port.in;

import java.util.List;

import com.arcoymetal.arcobackend.timeattendance.internal.application.command.RecordAttendanceIncidentRangeCommand;
import com.arcoymetal.arcobackend.timeattendance.internal.application.dto.AttendanceIncidentDetails;

public interface RecordAttendanceIncidentRangeUseCase {
    List<AttendanceIncidentDetails> recordRange(RecordAttendanceIncidentRangeCommand command);
}
