package com.rodiugurlu.orderservice.dto.event;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class BookingCreatedEvent {
    private String seatNumber;
    private Long userId;
}