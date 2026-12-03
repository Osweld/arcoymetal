package com.arcoymetal.arcobackend.timeattendance.internal.infrastructure.web.controller;

import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.arcoymetal.arcobackend.timeattendance.internal.application.command.ApproveAttendanceIncidentCommand;
import com.arcoymetal.arcobackend.timeattendance.internal.application.port.in.ApproveAttendanceIncidentUseCase;
import com.arcoymetal.arcobackend.timeattendance.internal.infrastructure.web.mapper.TimeAttendanceWebMapper;
import com.arcoymetal.arcobackend.timeattendance.internal.infrastructure.web.response.AttendanceIncidentResponse;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/attendance-incidents")
@RequiredArgsConstructor
public class ApproveAttendanceIncidentController {

    private final ApproveAttendanceIncidentUseCase approveAttendanceIncidentUseCase;
    private final TimeAttendanceWebMapper webMapper;

    @PostMapping("/{incidentId}/approve")
    public ResponseEntity<AttendanceIncidentResponse> approve(@PathVariable UUID incidentId) {
        var actor = SecurityActorSupport.currentActor();
        var details = approveAttendanceIncidentUseCase.approve(
                new ApproveAttendanceIncidentCommand(incidentId, actor.userId())
        );
        return ResponseEntity.ok(webMapper.toIncidentResponse(details));
    }
}
