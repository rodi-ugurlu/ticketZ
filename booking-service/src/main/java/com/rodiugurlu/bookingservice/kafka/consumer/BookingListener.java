package com.rodiugurlu.bookingservice.kafka.consumer;

import com.rodiugurlu.common.event.PaymentFailedEvent;
import com.rodiugurlu.bookingservice.entity.Seat;
import com.rodiugurlu.bookingservice.enums.SeatStatus;
import com.rodiugurlu.bookingservice.repository.SeatRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class BookingListener {

    private final SeatRepository seatRepository;
    private final RedissonClient redissonClient;

    @KafkaListener(topics = "payment-failed", groupId = "ticketZ-booking-group", containerFactory = "paymentFailedKafkaListenerContainerFactory")
    public void handlePaymentFailed(PaymentFailedEvent event) {
        log.warn("Ödeme başarısız eventi alındı: orderId={}, seatNumber={}",
                event.getOrderId(), event.getSeatNumber());

        Seat seat = seatRepository.findBySeatNumber(event.getSeatNumber())
                .orElseThrow(() -> new RuntimeException("Koltuk bulunamadı"));

        seat.setSeatStatus(SeatStatus.AVAILABLE);
        seatRepository.save(seat);

        String lockKey = "seatLock:" + event.getSeatNumber();
        RLock lock = redissonClient.getLock(lockKey);
        if (lock.isLocked()) {
            lock.forceUnlock();
        }

        log.info("ROLLBACK BAŞARILI: Koltuk {} tekrar AVAILABLE yapıldı.", event.getSeatNumber());
    }
}