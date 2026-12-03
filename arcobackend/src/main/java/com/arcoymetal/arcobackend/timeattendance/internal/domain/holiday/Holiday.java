package com.arcoymetal.arcobackend.timeattendance.internal.domain.holiday;

import java.time.LocalDate;
import java.util.Objects;

public class Holiday {

    private static final int MAX_NAME_LENGTH = 120;
    private static final int MAX_DESCRIPTION_LENGTH = 500;

    private final HolidayId id;
    private LocalDate holidayDate;
    private String name;
    private String description;

    private Holiday(HolidayId id, LocalDate holidayDate, String name, String description) {
        this.id = Objects.requireNonNull(id, "El identificador del asueto es obligatorio.");
        this.holidayDate = validateDate(holidayDate);
        this.name = validateName(name);
        this.description = normalizeDescription(description);
    }

    public static Holiday create(LocalDate holidayDate, String name, String description) {
        return new Holiday(HolidayId.generate(), holidayDate, name, description);
    }

    public static Holiday reconstitute(HolidayId id, LocalDate holidayDate, String name, String description) {
        return new Holiday(id, holidayDate, name, description);
    }

    public void update(LocalDate holidayDate, String name, String description) {
        this.holidayDate = validateDate(holidayDate);
        this.name = validateName(name);
        this.description = normalizeDescription(description);
    }

    private static LocalDate validateDate(LocalDate date) {
        if (date == null) {
            throw new IllegalArgumentException("La fecha del día de asueto es obligatoria.");
        }
        return date;
    }

    private static String validateName(String rawName) {
        if (rawName == null || rawName.isBlank()) {
            throw new IllegalArgumentException("El nombre del día de asueto es obligatorio.");
        }
        String trimmed = rawName.trim();
        if (trimmed.length() > MAX_NAME_LENGTH) {
            throw new IllegalArgumentException(
                    "El nombre del día de asueto no puede exceder " + MAX_NAME_LENGTH + " caracteres."
            );
        }
        return trimmed;
    }

    private static String normalizeDescription(String rawDescription) {
        if (rawDescription == null || rawDescription.isBlank()) {
            return null;
        }
        String trimmed = rawDescription.trim();
        if (trimmed.length() > MAX_DESCRIPTION_LENGTH) {
            throw new IllegalArgumentException(
                    "La descripción del día de asueto no puede exceder " + MAX_DESCRIPTION_LENGTH + " caracteres."
            );
        }
        return trimmed;
    }

    public HolidayId getId() {
        return id;
    }

    public LocalDate getHolidayDate() {
        return holidayDate;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }
}
