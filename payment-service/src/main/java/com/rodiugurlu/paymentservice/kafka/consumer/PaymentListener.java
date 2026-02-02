package com.rodiugurlu.paymentservice.kafka.consumer;

import com.rodiugurlu.common.event.OrderCreatedEvent;
import com.rodiugurlu.common.event.PaymentCompletedEvent;
import com.rodiugurlu.common.event.PaymentFailedEvent;
import com.rodiugurlu.paymentservice.entity.Payment;
import com.rodiugurlu.paymentservice.enums.PaymentStatus;
import com.rodiugurlu.paymentservice.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.Random;

@Slf4j
@RequiredArgsConstructor
@Service
public class PaymentListener {

    private final PaymentRepository paymentRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @KafkaListener(topics = "order-created", groupId = "ticketZ-payment-group", containerFactory = "orderCreatedKafkaListenerContainerFactory")
    public void handleOrderCreated(OrderCreatedEvent event) {
        log.info("OrderCreatedEvent alındı: orderId={}, amount={}",
                event.getOrderId(), event.getAmount());

        Payment payment = Payment.builder()
                .orderId(event.getOrderId())
                .amount(event.getAmount())
                .status(PaymentStatus.PENDING)
                .build();

        boolean isPaymentSuccessful = new Random().nextBoolean();

        if (isPaymentSuccessful) {
            payment.setStatus(PaymentStatus.COMPLETED);
            paymentRepository.save(payment);
            log.info("Ödeme başarılı! PaymentId: {}", payment.getId());

            PaymentCompletedEvent completedEvent = new PaymentCompletedEvent(
                    event.getOrderId(),
                    event.getUserId(),
                    event.getSeatNumber(),
                    "test@ticketz.com");
            kafkaTemplate.send("payment-completed", completedEvent);
            log.info("PaymentCompletedEvent gönderildi");
        } else {
            payment.setStatus(PaymentStatus.FAILED);
            paymentRepository.save(payment);
            log.warn("Ödeme başarısız! PaymentId: {}", payment.getId());

            PaymentFailedEvent failedEvent = new PaymentFailedEvent(
                    event.getOrderId(),
                    event.getUserId(),
                    event.getSeatNumber());
            kafkaTemplate.send("payment-failed", failedEvent);
            log.info("PaymentFailedEvent gönderildi");
        }
    }
}