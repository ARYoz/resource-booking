package com.resourcebooking.booking;

import java.time.LocalDateTime;

public record BookingResponse(
        Long id,
        Long resourceId,
        LocalDateTime startTime,
        LocalDateTime endTime
) {
}