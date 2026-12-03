package com.arcoymetal.arcobackend.timeattendance.internal.infrastructure.web.controller;

import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.arcoymetal.arcobackend.timeattendance.internal.application.port.in.GetAttendanceIncidentUseCase;
import com.arcoymetal.arcobackend.timeattendance.internal.infrastructure.web.mapper.TimeAttendanceWebMapper;
import com.arcoymetal.arcobackend.timeattendance.internal.infrastructure.web.response.AttendanceIncidentResponse;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/attendance-incidents")
@RequiredArgsConstructor
public class GetAttendanceIncidentController {

    private final GetAttendanceIncidentUseCase getAttendanceIncidentUseCase;
    private final TimeAttendanceWebMapper webMapper;

    @GetMapping("/{incidentId}")
    public ResponseEntity<AttendanceIncidentResponse> getById(@PathVariable UUID incidentId) {
        var details = getAttendanceIncidentUseCase.getById(incidentId);
        return ResponseEntity.ok(webMapper.toIncidentResponse(details));
    }
}
