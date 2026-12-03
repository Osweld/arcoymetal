package com.arcoymetal.arcobackend.timeattendance.internal.application.dto;

import java.time.LocalDate;
import java.util.UUID;

public record HolidayDetails(
        UUID id,
        LocalDate holidayDate,
        String name,
        String description
) {
}
