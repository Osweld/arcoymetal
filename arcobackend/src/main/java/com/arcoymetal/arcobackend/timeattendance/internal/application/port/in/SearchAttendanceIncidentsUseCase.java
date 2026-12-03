package com.arcoymetal.arcobackend.timeattendance.internal.application.port.in;

import com.arcoymetal.arcobackend.timeattendance.internal.application.dto.AttendanceIncidentDetails;
import com.arcoymetal.arcobackend.timeattendance.internal.application.dto.PageResult;
import com.arcoymetal.arcobackend.timeattendance.internal.application.query.SearchAttendanceIncidentsQuery;

public interface SearchAttendanceIncidentsUseCase {
    PageResult<AttendanceIncidentDetails> search(SearchAttendanceIncidentsQuery query);
}
