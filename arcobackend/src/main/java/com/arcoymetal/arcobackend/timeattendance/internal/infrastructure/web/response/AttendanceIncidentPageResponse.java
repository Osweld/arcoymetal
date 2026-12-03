package com.arcoymetal.arcobackend.timeattendance.internal.infrastructure.web.response;

import java.util.List;

public record AttendanceIncidentPageResponse(
        List<AttendanceIncidentResponse> content,
        int page,
        int size,
        long totalElements,
        int totalPages,
        boolean hasNext,
        boolean hasPrevious
) {
}
