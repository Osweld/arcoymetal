package com.arcoymetal.arcobackend.timeattendance.internal.infrastructure.web.controller;

import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.arcoymetal.arcobackend.timeattendance.internal.application.command.UpdateAttendanceIncidentCommand;
import com.arcoymetal.arcobackend.timeattendance.internal.application.port.in.UpdateAttendanceIncidentUseCase;
import com.arcoymetal.arcobackend.timeattendance.internal.infrastructure.web.mapper.TimeAttendanceWebMapper;
import com.arcoymetal.arcobackend.timeattendance.internal.infrastructure.web.request.UpdateAttendanceIncidentRequest;
import com.arcoymetal.arcobackend.timeattendance.internal.infrastructure.web.response.AttendanceIncidentResponse;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/attendance-incidents")
@RequiredArgsConstructor
public class UpdateAttendanceIncidentController {

    private final UpdateAttendanceIncidentUseCase updateAttendanceIncidentUseCase;
    private final TimeAttendanceWebMapper webMapper;

    @PutMapping("/{incidentId}")
    public ResponseEntity<AttendanceIncidentResponse> update(
            @PathVariable UUID incidentId,
            @Valid @RequestBody UpdateAttendanceIncidentRequest request
    ) {
        var actor = SecurityActorSupport.currentActor();
        var details = updateAttendanceIncidentUseCase.update(new UpdateAttendanceIncidentCommand(
                incidentId,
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
        return ResponseEntity.ok(webMapper.toIncidentResponse(details));
    }
}
