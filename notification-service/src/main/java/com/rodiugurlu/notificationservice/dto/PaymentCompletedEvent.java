package com.rodiugurlu.notificationservice.dto;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PaymentCompletedEvent {
    private Long orderId;
    private Long userId;
    private String seatNumber;
    private String email; // Kullanıcı maili (Simülasyon için "test@ticketz.com" basacağız)
}