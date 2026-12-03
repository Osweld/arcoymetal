package com.arcoymetal.arcobackend.timeattendance.internal.infrastructure.web.response;

import java.time.LocalDate;
import java.util.UUID;

public record HolidayResponse(
        UUID id,
        LocalDate holidayDate,
        String name,
        String description
) {
}
