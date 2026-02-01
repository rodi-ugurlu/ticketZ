package com.rodiugurlu.notificationservice.kafka.consumer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rodiugurlu.notificationservice.dto.PaymentCompletedEvent;
import com.rodiugurlu.notificationservice.entity.Notification;
import com.rodiugurlu.notificationservice.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationListener {

    private final NotificationRepository notificationRepository;
    private final JavaMailSender mailSender; // Spring Mail Sender
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "payment-completed", groupId = "ticketZ-notification-group")
    public void handlePaymentCompleted(String message) {
        log.info("Bildirim servisine mesaj geldi: {}", message);

        try {
            // 1. JSON Parse
            PaymentCompletedEvent event = objectMapper.readValue(message, PaymentCompletedEvent.class);

            // 2. Email Gönder (Mailpit)
            String emailBody = "Merhaba User " + event.getUserId() + ",\n\n" +
                    "Biletiniz başarıyla alındı!\n" +
                    "Koltuk: " + event.getSeatNumber() + "\n" +
                    "Sipariş No: " + event.getOrderId() + "\n\n" +
                    "İyi eğlenceler dileriz.";

            sendEmail(event.getEmail(), "Biletiniz Hazır! 🎟️", emailBody);

            // 3. Mongo'ya Kaydet (Loglama)
            Notification notification = Notification.builder()
                    .userId(event.getUserId())
                    .recipientEmail(event.getEmail())
                    .message(emailBody)
                    .sentAt(LocalDateTime.now())
                    .build();

            notificationRepository.save(notification);
            log.info("Bildirim Mongo'ya kaydedildi: {}", notification.getId());

        } catch (JsonProcessingException e) {
            log.error("JSON Hatası Notification: ", e);
        }
    }

    private void sendEmail(String to, String subject, String text) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom("noreply@ticketz.com");
        message.setTo(to);
        message.setSubject(subject);
        message.setText(text);
        mailSender.send(message);
        log.info("Email gönderildi -> {}", to);
    }
}