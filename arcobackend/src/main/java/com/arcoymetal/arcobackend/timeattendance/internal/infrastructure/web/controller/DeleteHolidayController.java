package com.arcoymetal.arcobackend.timeattendance.internal.infrastructure.web.controller;

import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.arcoymetal.arcobackend.timeattendance.internal.application.command.DeleteHolidayCommand;
import com.arcoymetal.arcobackend.timeattendance.internal.application.port.in.DeleteHolidayUseCase;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/holidays")
@RequiredArgsConstructor
public class DeleteHolidayController {

    private final DeleteHolidayUseCase deleteHolidayUseCase;

    @DeleteMapping("/{holidayId}")
    public ResponseEntity<Void> delete(@PathVariable UUID holidayId) {
        deleteHolidayUseCase.delete(new DeleteHolidayCommand(holidayId));
        return ResponseEntity.noContent().build();
    }
}
