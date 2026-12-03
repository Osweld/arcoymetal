package com.arcoymetal.arcobackend.timeattendance.internal.infrastructure.web.controller;

import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.arcoymetal.arcobackend.timeattendance.internal.application.command.UpdateHolidayCommand;
import com.arcoymetal.arcobackend.timeattendance.internal.application.port.in.UpdateHolidayUseCase;
import com.arcoymetal.arcobackend.timeattendance.internal.infrastructure.web.mapper.TimeAttendanceWebMapper;
import com.arcoymetal.arcobackend.timeattendance.internal.infrastructure.web.request.UpdateHolidayRequest;
import com.arcoymetal.arcobackend.timeattendance.internal.infrastructure.web.response.HolidayResponse;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/holidays")
@RequiredArgsConstructor
public class UpdateHolidayController {

    private final UpdateHolidayUseCase updateHolidayUseCase;
    private final TimeAttendanceWebMapper webMapper;

    @PutMapping("/{holidayId}")
    public ResponseEntity<HolidayResponse> update(
            @PathVariable UUID holidayId,
            @Valid @RequestBody UpdateHolidayRequest request
    ) {
        var details = updateHolidayUseCase.update(new UpdateHolidayCommand(
                holidayId,
                request.holidayDate(),
                request.name(),
                request.description()
        ));
        return ResponseEntity.ok(webMapper.toHolidayResponse(details));
    }
}
