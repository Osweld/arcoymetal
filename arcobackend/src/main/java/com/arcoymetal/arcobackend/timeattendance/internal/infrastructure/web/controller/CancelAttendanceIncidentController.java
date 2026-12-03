package com.arcoymetal.arcobackend.timeattendance.internal.infrastructure.web.controller;

import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.arcoymetal.arcobackend.timeattendance.internal.application.command.CancelAttendanceIncidentCommand;
import com.arcoymetal.arcobackend.timeattendance.internal.application.port.in.CancelAttendanceIncidentUseCase;
import com.arcoymetal.arcobackend.timeattendance.internal.infrastructure.web.mapper.TimeAttendanceWebMapper;
import com.arcoymetal.arcobackend.timeattendance.internal.infrastructure.web.request.CancelAttendanceIncidentRequest;
import com.arcoymetal.arcobackend.timeattendance.internal.infrastructure.web.response.AttendanceIncidentResponse;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/attendance-incidents")
@RequiredArgsConstructor
public class CancelAttendanceIncidentController {

    private final CancelAttendanceIncidentUseCase cancelAttendanceIncidentUseCase;
    private final TimeAttendanceWebMapper webMapper;

    @PostMapping("/{incidentId}/cancel")
    public ResponseEntity<AttendanceIncidentResponse> cancel(
            @PathVariable UUID incidentId,
            @Valid @RequestBody(required = false) CancelAttendanceIncidentRequest request
    ) {
        var actor = SecurityActorSupport.currentActor();
        String reason = request != null ? request.cancellationReason() : null;
        var details = cancelAttendanceIncidentUseCase.cancel(new CancelAttendanceIncidentCommand(
                incidentId,
                reason,
                actor.userId(),
                actor.isAdmin()
        ));
        return ResponseEntity.ok(webMapper.toIncidentResponse(details));
    }
}
