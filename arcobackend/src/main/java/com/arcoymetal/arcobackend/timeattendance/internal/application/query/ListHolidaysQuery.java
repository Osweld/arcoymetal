package com.arcoymetal.arcobackend.timeattendance.internal.application.query;

import java.time.LocalDate;

public record ListHolidaysQuery(
        Integer year,
        LocalDate fromDate,
        LocalDate toDate
) {
}
