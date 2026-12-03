package com.arcoymetal.arcobackend.timeattendance.internal.application.port.in;

import java.util.List;

import com.arcoymetal.arcobackend.timeattendance.internal.application.dto.HolidayDetails;
import com.arcoymetal.arcobackend.timeattendance.internal.application.query.ListHolidaysQuery;

public interface ListHolidaysUseCase {
    List<HolidayDetails> list(ListHolidaysQuery query);
}
