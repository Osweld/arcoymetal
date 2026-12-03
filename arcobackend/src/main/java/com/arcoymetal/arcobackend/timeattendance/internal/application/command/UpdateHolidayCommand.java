package com.arcoymetal.arcobackend.timeattendance.internal.application.command;

import java.time.LocalDate;
import java.util.UUID;

public record UpdateHolidayCommand(
        UUID holidayId,
        LocalDate holidayDate,
        String name,
        String description
) {
}
