package com.rodiugurlu.bookingservice.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rodiugurlu.bookingservice.dto.request.event.BookingCreatedEvent; // Importuna dikkat et
import com.rodiugurlu.bookingservice.dto.request.response.DtoSeat;
import com.rodiugurlu.bookingservice.entity.Seat;
import com.rodiugurlu.bookingservice.enums.SeatStatus;
import com.rodiugurlu.bookingservice.mapper.BookingMapper;
import com.rodiugurlu.bookingservice.repository.SeatRepository;
import com.rodiugurlu.bookingservice.service.IBookingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Slf4j
public class BookingServiceImpl implements IBookingService {

    private final SeatRepository seatRepository;
    private final RedissonClient redissonClient;
    private final BookingMapper bookingMapper;
    private final KafkaTemplate<String, String> kafkaTemplate; // <String, String> yaptık
    private final ObjectMapper objectMapper; // Config'den gelen ObjectMapper

    public String createBooking(String seatNumber, Long userId) {

        String lockKey = "seatLock:" + seatNumber;
        RLock lock = redissonClient.getLock(lockKey);

        try {
            boolean isLockYours = lock.tryLock(5, 10, TimeUnit.SECONDS);

            if (!isLockYours) {
                return "Şu an bu koltuk için işlem yapılıyor, lütfen tekrar deneyin.";
            }

            Seat seat = seatRepository.findBySeatNumber(seatNumber)
                    .orElseThrow(() -> new RuntimeException("Koltuk bulunamadı"));

            if (seat.getSeatStatus() != SeatStatus.AVAILABLE) {
                return "Üzgünüz, koltuk az önce başkası tarafından kapıldı.";
            }

            // 1. DB İşlemi
            seat.setSeatStatus(SeatStatus.LOCKED);
            seatRepository.save(seat);

            // 2. KAFKA İşlemi (Manuel Serialization)
            try {
                // Event nesnesini oluştur
                BookingCreatedEvent event = new BookingCreatedEvent(seatNumber, userId);

                // 🔥 KRİTİK DÜZELTME: Nesneyi JSON String'e çevir 🔥
                String eventAsJson = objectMapper.writeValueAsString(event);

                // Kafka'ya String olarak gönder
                kafkaTemplate.send("booking-created", eventAsJson);

                log.info("Kafka Event JSON olarak gönderildi: {}", eventAsJson);

            } catch (JsonProcessingException e) {
                // Eğer JSON'a çeviremezsek (çok düşük ihtimal) en azından loglayalım ve işlemi geri alalım
                log.error("Event JSON'a çevrilemedi!", e);
                throw new RuntimeException("Sistem hatası: Event oluşturulamadı.");
            }

            return "Koltuk sizin için ayrıldı! Ödeme adımına geçiliyor...";

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return "İşlem kesintiye uğradı.";
        } finally {
            if (lock.isLocked() && lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    @Override
    public List<DtoSeat> getAllSeats() {
        List<Seat> seatList = seatRepository.findAll();
        return bookingMapper.entityListToDtoList(seatList);
    }
}