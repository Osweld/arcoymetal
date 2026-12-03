package com.arcoymetal.arcobackend.timeattendance.internal.domain.incident;

import java.time.LocalTime;
import java.util.Objects;

public record TimeRange(LocalTime startTime, LocalTime endTime) {

    public static final int MINUTES_PER_DAY = 24 * 60;
    public static final int MAX_DURATION_MINUTES = 16 * 60;

    public TimeRange {
        Objects.requireNonNull(startTime, "La hora de inicio es obligatoria.");
        Objects.requireNonNull(endTime, "La hora de fin es obligatoria.");
        if (startTime.equals(endTime)) {
            throw new IllegalArgumentException("La hora de inicio y la hora de fin no pueden ser iguales.");
        }
        int duration = computeDurationMinutes(startTime, endTime);
        if (duration > MAX_DURATION_MINUTES) {
            throw new IllegalArgumentException(
                    "El rango horario no puede exceder 16 horas continuas en un mismo registro."
            );
        }
    }

    public int startMinuteOfDay() {
        return startTime.getHour() * 60 + startTime.getMinute();
    }

    public int endMinuteExtended() {
        return startMinuteOfDay() + durationMinutes();
    }

    public int durationMinutes() {
        return computeDurationMinutes(startTime, endTime);
    }

    public boolean crossesMidnight() {
        return endTime.isBefore(startTime);
    }

    public boolean overlapsWith(TimeRange other) {
        Objects.requireNonNull(other, "El rango horario a comparar es obligatorio.");
        int thisStart = this.startMinuteOfDay();
        int thisEnd = this.endMinuteExtended();
        int otherStart = other.startMinuteOfDay();
        int otherEnd = other.endMinuteExtended();

        return thisStart < otherEnd && otherStart < thisEnd;
    }

    private static int computeDurationMinutes(LocalTime start, LocalTime end) {
        int startMin = start.getHour() * 60 + start.getMinute();
        int endMin = end.getHour() * 60 + end.getMinute();
        if (endMin > startMin) {
            return endMin - startMin;
        }
        return (MINUTES_PER_DAY - startMin) + endMin;
    }
}
