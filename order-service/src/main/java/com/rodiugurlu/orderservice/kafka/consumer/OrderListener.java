package com.rodiugurlu.orderservice.kafka.consumer;

import com.rodiugurlu.common.event.BookingCreatedEvent;
import com.rodiugurlu.common.event.OrderCreatedEvent;
import com.rodiugurlu.common.event.PaymentFailedEvent;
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

    @KafkaListener(topics = "booking-created", groupId = "ticketZ-order-group", containerFactory = "bookingCreatedKafkaListenerContainerFactory")
    public void handleBookingCreated(BookingCreatedEvent event) {
        log.info("BookingCreatedEvent alındı: seatNumber={}, userId={}",
                event.getSeatNumber(), event.getUserId());

        Order order = Order.builder()
                .userId(event.getUserId())
                .seatNumber(event.getSeatNumber())
                .amount(new BigDecimal("100.00"))
                .status(OrderStatus.PENDING)
                .build();
        orderRepository.save(order);
        log.info("Sipariş kaydedildi, ID: {}", order.getId());

        OrderCreatedEvent orderEvent = new OrderCreatedEvent(
                order.getId(),
                order.getUserId(),
                order.getAmount(),
                order.getSeatNumber());

        kafkaTemplate.send("order-created", orderEvent);
        log.info("OrderCreatedEvent Kafka'ya gönderildi: orderId={}", order.getId());
    }

    @KafkaListener(topics = "payment-failed", groupId = "ticketZ-order-group", containerFactory = "paymentFailedKafkaListenerContainerFactory")
    public void handlePaymentFailed(PaymentFailedEvent event) {
        log.warn("Ödeme başarısız eventi alındı: orderId={}", event.getOrderId());

        Order order = orderRepository.findById(event.getOrderId())
                .orElseThrow(() -> new RuntimeException("Sipariş bulunamadı"));

        order.setStatus(OrderStatus.CANCELLED);
        orderRepository.save(order);
        log.info("Sipariş iptal edildi, orderId: {}", event.getOrderId());
    }
}