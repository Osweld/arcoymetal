package com.arcoymetal.arcobackend.timeattendance.internal.application.port.in;

import com.arcoymetal.arcobackend.timeattendance.internal.application.command.DeleteHolidayCommand;

public interface DeleteHolidayUseCase {
    void delete(DeleteHolidayCommand command);
}
