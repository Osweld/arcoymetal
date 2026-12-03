package com.arcoymetal.arcobackend.timeattendance.internal.infrastructure.web.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.arcoymetal.arcobackend.timeattendance.internal.application.command.RecordAttendanceIncidentRangeCommand;
import com.arcoymetal.arcobackend.timeattendance.internal.application.port.in.RecordAttendanceIncidentRangeUseCase;
import com.arcoymetal.arcobackend.timeattendance.internal.infrastructure.web.mapper.TimeAttendanceWebMapper;
import com.arcoymetal.arcobackend.timeattendance.internal.infrastructure.web.request.RecordAttendanceIncidentRangeRequest;
import com.arcoymetal.arcobackend.timeattendance.internal.infrastructure.web.response.AttendanceIncidentResponse;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/attendance-incidents")
@RequiredArgsConstructor
public class RecordAttendanceIncidentRangeController {

    private final RecordAttendanceIncidentRangeUseCase recordAttendanceIncidentRangeUseCase;
    private final TimeAttendanceWebMapper webMapper;

    @PostMapping("/range")
    public ResponseEntity<List<AttendanceIncidentResponse>> recordRange(
            @Valid @RequestBody RecordAttendanceIncidentRangeRequest request
    ) {
        var actor = SecurityActorSupport.currentActor();
        var details = recordAttendanceIncidentRangeUseCase.recordRange(
                new RecordAttendanceIncidentRangeCommand(
                        request.employeeId(),
                        request.startDate(),
                        request.endDate(),
                        request.incidentType(),
                        request.referenceDocument(),
                        request.notes(),
                        actor.userId(),
                        actor.isAdmin()
                )
        );
        List<AttendanceIncidentResponse> response = details.stream()
                .map(webMapper::toIncidentResponse)
                .toList();
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
