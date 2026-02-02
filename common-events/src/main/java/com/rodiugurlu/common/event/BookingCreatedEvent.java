package com.rodiugurlu.common.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Booking-service tarafından gönderilir.
 * Order-service tarafından dinlenir.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class BookingCreatedEvent {
    private String seatNumber;
    private Long userId;
}
