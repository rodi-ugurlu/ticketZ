package com.rodiugurlu.orderservice.kafka.consumer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rodiugurlu.orderservice.dto.event.BookingCreatedEvent;
import com.rodiugurlu.orderservice.dto.event.OrderCreatedEvent;
import com.rodiugurlu.orderservice.dto.event.PaymentFailedEvent;
import com.rodiugurlu.orderservice.entity.Order;
import com.rodiugurlu.orderservice.enums.OrderStatus;
import com.rodiugurlu.orderservice.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Slf4j
@RequiredArgsConstructor
@Service
public class OrderListener {

    private final OrderRepository orderRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "booking-created", groupId = "ticketZ-order-group")
    public void handleBookingCreated(String message) {
        log.info("KAFKADAN HAM JSON GELDİ: {}", message);

        try {
            // 1. JSON -> Java Object (Consumer Kısmı)
            BookingCreatedEvent event = objectMapper.readValue(message, BookingCreatedEvent.class);

            Order order = Order.builder()
                    .userId(event.getUserId())
                    .seatNumber(event.getSeatNumber())
                    .amount(new BigDecimal("100.00"))
                    .status(OrderStatus.PENDING)
                    .build();
            orderRepository.save(order);
            log.info("SIPARIS KAYDEDILDI ID: {}", order.getId());

            // 2. Java Object Hazırla
            OrderCreatedEvent orderEvent = new OrderCreatedEvent();
            orderEvent.setOrderId(order.getId());
            orderEvent.setUserId(order.getUserId());
            orderEvent.setAmount(order.getAmount());
            orderEvent.setSeatNumber(order.getSeatNumber());

            // 🔥 DÜZELTME BURADA: Object -> JSON String (Producer Kısmı) 🔥
            String jsonMessage = objectMapper.writeValueAsString(orderEvent);

            kafkaTemplate.send("order-created", jsonMessage);
            log.info("Payment service icin JSON string firlatildi: {}", jsonMessage);

        } catch (JsonProcessingException e) {
            log.error("JSON Hatası: {}", message, e);
        }
    }

    @KafkaListener(topics = "payment-failed", groupId = "ticketZ-order-group")
    public void handlePaymentFailed(String message) {
        log.warn("ODEME BASARISIZ MESAJI ALINDI: {}", message);
        try {
            PaymentFailedEvent event = objectMapper.readValue(message, PaymentFailedEvent.class);
            Order order = orderRepository.findById(event.getOrderId())
                    .orElseThrow(() -> new RuntimeException("SIPARIS BULUNAMADI"));
            order.setStatus(OrderStatus.CANCELLED);
            orderRepository.save(order);
            log.info("SIPARIS IPTAL EDILDI ORDER ID : {}", event.getOrderId());
        } catch (JsonProcessingException e) {
            log.error("JSON Hatası (Rollback): {}", message, e);
        }
    }
}