package com.arcoymetal.arcobackend.timeattendance.internal.infrastructure.web.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.arcoymetal.arcobackend.timeattendance.internal.application.command.RecordAttendanceIncidentCommand;
import com.arcoymetal.arcobackend.timeattendance.internal.application.port.in.RecordAttendanceIncidentUseCase;
import com.arcoymetal.arcobackend.timeattendance.internal.infrastructure.web.mapper.TimeAttendanceWebMapper;
import com.arcoymetal.arcobackend.timeattendance.internal.infrastructure.web.request.RecordAttendanceIncidentRequest;
import com.arcoymetal.arcobackend.timeattendance.internal.infrastructure.web.response.AttendanceIncidentResponse;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/attendance-incidents")
@RequiredArgsConstructor
public class RecordAttendanceIncidentController {

    private final RecordAttendanceIncidentUseCase recordAttendanceIncidentUseCase;
    private final TimeAttendanceWebMapper webMapper;

    @PostMapping
    public ResponseEntity<AttendanceIncidentResponse> record(
            @Valid @RequestBody RecordAttendanceIncidentRequest request
    ) {
        var actor = SecurityActorSupport.currentActor();
        var details = recordAttendanceIncidentUseCase.record(new RecordAttendanceIncidentCommand(
                request.employeeId(),
                request.incidentDate(),
                request.incidentType(),
                request.unit(),
                request.quantity(),
                request.startTime(),
                request.endTime(),
                request.referenceDocument(),
                request.notes(),
                actor.userId(),
                actor.isAdmin()
        ));
        return ResponseEntity.status(HttpStatus.CREATED).body(webMapper.toIncidentResponse(details));
    }
}
