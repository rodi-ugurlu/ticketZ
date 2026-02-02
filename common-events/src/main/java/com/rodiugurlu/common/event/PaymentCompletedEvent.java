package com.rodiugurlu.common.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Payment-service tarafından gönderilir (ödeme başarılı).
 * Notification-service tarafından dinlenir.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PaymentCompletedEvent {
    private Long orderId;
    private Long userId;
    private String seatNumber;
    private String email;
}
