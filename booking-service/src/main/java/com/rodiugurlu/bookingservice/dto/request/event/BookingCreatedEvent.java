package com.rodiugurlu.bookingservice.dto.request.event;
import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class BookingCreatedEvent {
    private String seatNumber;
    private Long userId;
}
