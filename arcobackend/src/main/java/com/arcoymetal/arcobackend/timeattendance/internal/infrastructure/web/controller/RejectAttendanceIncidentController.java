package com.arcoymetal.arcobackend.timeattendance.internal.infrastructure.web.controller;

import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.arcoymetal.arcobackend.timeattendance.internal.application.command.RejectAttendanceIncidentCommand;
import com.arcoymetal.arcobackend.timeattendance.internal.application.port.in.RejectAttendanceIncidentUseCase;
import com.arcoymetal.arcobackend.timeattendance.internal.infrastructure.web.mapper.TimeAttendanceWebMapper;
import com.arcoymetal.arcobackend.timeattendance.internal.infrastructure.web.request.RejectAttendanceIncidentRequest;
import com.arcoymetal.arcobackend.timeattendance.internal.infrastructure.web.response.AttendanceIncidentResponse;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/attendance-incidents")
@RequiredArgsConstructor
public class RejectAttendanceIncidentController {

    private final RejectAttendanceIncidentUseCase rejectAttendanceIncidentUseCase;
    private final TimeAttendanceWebMapper webMapper;

    @PostMapping("/{incidentId}/reject")
    public ResponseEntity<AttendanceIncidentResponse> reject(
            @PathVariable UUID incidentId,
            @Valid @RequestBody RejectAttendanceIncidentRequest request
    ) {
        var actor = SecurityActorSupport.currentActor();
        var details = rejectAttendanceIncidentUseCase.reject(new RejectAttendanceIncidentCommand(
                incidentId,
                request.rejectionReason(),
                actor.userId()
        ));
        return ResponseEntity.ok(webMapper.toIncidentResponse(details));
    }
}
