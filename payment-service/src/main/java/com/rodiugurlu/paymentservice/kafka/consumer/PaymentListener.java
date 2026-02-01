package com.rodiugurlu.paymentservice.kafka.consumer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rodiugurlu.paymentservice.dto.event.OrderCreatedEvent;
import com.rodiugurlu.paymentservice.dto.event.PaymentCompletedEvent;
import com.rodiugurlu.paymentservice.dto.event.PaymentFailedEvent;
import com.rodiugurlu.paymentservice.entity.Payment;
import com.rodiugurlu.paymentservice.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Slf4j
@RequiredArgsConstructor
@Service
public class PaymentListener {

    private final PaymentRepository paymentRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final ObjectMapper objectMapper; // ObjectMapper'ı inject et

    @KafkaListener(topics = "order-created", groupId = "ticketZ-payment-group")
    public void handleOrderCreated(String message) { // String alıyoruz
        log.info("ODEME ISTEGI HAM JSON: {}", message);

        try {
            // 1. JSON -> Object
            OrderCreatedEvent event = objectMapper.readValue(message, OrderCreatedEvent.class);

            boolean isPaymentSuccess = (event.getUserId() % 2 == 0);
            String status = isPaymentSuccess ? "SUCCESS" : "FAILED";

            Payment payment = Payment.builder()
                    .orderId(event.getOrderId())
                    .amount(event.getAmount())
                    .status(status)
                    .paymentDate(LocalDateTime.now())
                    .build();

            paymentRepository.save(payment);

            if (isPaymentSuccess) {
                log.info("✅ Ödeme BAŞARILI.");
                PaymentCompletedEvent successEvent = new PaymentCompletedEvent(
                        event.getOrderId(),
                        event.getUserId(),
                        event.getSeatNumber(),
                        "user" + event.getUserId() + "@ticketz.com" // Dummy mail adresi
                );
                try {
                    // JSON String'e çevir ve gönder
                    String jsonMessage = objectMapper.writeValueAsString(successEvent);
                    kafkaTemplate.send("payment-completed", jsonMessage);
                    log.info("Payment Completed Event atıldı: {}", jsonMessage);
                } catch (JsonProcessingException e) {
                    log.error("JSON Hatası Success: ", e);
                }
            } else {
                log.error("❌ Ödeme BAŞARISIZ! Rollback başlatılıyor...");

                PaymentFailedEvent failedEvent = new PaymentFailedEvent();
                failedEvent.setOrderId(event.getOrderId());
                failedEvent.setSeatNumber(event.getSeatNumber());
                failedEvent.setUserId(event.getUserId());

                // 🔥 DÜZELTME BURADA: Object -> JSON String 🔥
                String jsonRollbackMessage = objectMapper.writeValueAsString(failedEvent);

                kafkaTemplate.send("payment-failed", jsonRollbackMessage);
                log.info("Rollback eventi JSON olarak atıldı: {}", jsonRollbackMessage);
            }
        } catch (JsonProcessingException e) {
            log.error("JSON Hatası Payment: {}", message, e);
        }
    }
}