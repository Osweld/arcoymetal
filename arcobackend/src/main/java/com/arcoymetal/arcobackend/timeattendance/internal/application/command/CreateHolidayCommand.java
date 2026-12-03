package com.arcoymetal.arcobackend.timeattendance.internal.application.command;

import java.time.LocalDate;

public record CreateHolidayCommand(
        LocalDate holidayDate,
        String name,
        String description
) {
}
