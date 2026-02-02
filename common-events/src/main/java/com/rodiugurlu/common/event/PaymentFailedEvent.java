package com.rodiugurlu.common.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Payment-service tarafından gönderilir (ödeme başarısız).
 * Order-service ve Booking-service tarafından dinlenir (rollback için).
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PaymentFailedEvent {
    private Long orderId;
    private Long userId;
    private String seatNumber;
}
