package com.rodiugurlu.bookingservice.kafka.consumer; // Paket ismine dikkat

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rodiugurlu.bookingservice.dto.request.event.PaymentFailedEvent;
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
    private final ObjectMapper objectMapper; // Config'den inject edilecek

    // 🔥 DÜZELTME: Parametre artık (PaymentFailedEvent event) DEĞİL, (String message) OLACAK 🔥
    @KafkaListener(topics = "payment-failed", groupId = "ticketZ-booking-group")
    public void handlePaymentFailed(String message) {
        log.warn("Ödeme başarısız eventi alındı (HAM JSON): {}", message);

        try {
            // 1. Manuel Dönüşüm: String -> Java Object
            PaymentFailedEvent event = objectMapper.readValue(message, PaymentFailedEvent.class);

            Seat seat = seatRepository.findBySeatNumber(event.getSeatNumber())
                    .orElseThrow(() -> new RuntimeException("Koltuk bulunamadı"));

            // 2. Koltuğu Boşa Çıkar
            seat.setSeatStatus(SeatStatus.AVAILABLE);
            seatRepository.save(seat);

            // 3. Redis Kilidini Temizle (Varsa)
            String lockKey = "seatLock:" + event.getSeatNumber();
            RLock lock = redissonClient.getLock(lockKey);
            if(lock.isLocked()) {
                lock.forceUnlock();
            }

            log.info("ROLLBACK BAŞARILI: Koltuk {} tekrar AVAILABLE yapıldı.", event.getSeatNumber());

        } catch (JsonProcessingException e) {
            log.error("JSON Çevirme Hatası Booking: {}", message, e);
        }
    }
}