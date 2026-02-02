package com.rodiugurlu.notificationservice.kafka.consumer;

import com.rodiugurlu.common.event.PaymentCompletedEvent;
import com.rodiugurlu.notificationservice.entity.Notification;
import com.rodiugurlu.notificationservice.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Slf4j
@RequiredArgsConstructor
@Service
public class NotificationListener {

    private final NotificationRepository notificationRepository;

    @KafkaListener(topics = "payment-completed", groupId = "ticketZ-notification-group", containerFactory = "paymentCompletedKafkaListenerContainerFactory")
    public void handlePaymentCompleted(PaymentCompletedEvent event) {
        log.info("PaymentCompletedEvent alındı: orderId={}, email={}",
                event.getOrderId(), event.getEmail());

        Notification notification = Notification.builder()
                .orderId(event.getOrderId())
                .userId(event.getUserId())
                .email(event.getEmail())
                .message("Biletiniz onaylandı! Koltuk: " + event.getSeatNumber())
                .sent(false)
                .build();
        notificationRepository.save(notification);

        // E-posta gönderim simülasyonu (gerçek mail servisi olmadan)
        log.info("📧 E-POSTA SİMÜLASYONU:");
        log.info("   Alıcı: {}", event.getEmail());
        log.info("   Konu: ticketZ - Bilet Onayı");
        log.info("   İçerik: Tebrikler! {} numaralı koltuğunuz onaylandı.", event.getSeatNumber());

        notification.setSent(true);
        notificationRepository.save(notification);
        log.info("Bildirim kaydedildi ve gönderildi olarak işaretlendi.");
    }
}