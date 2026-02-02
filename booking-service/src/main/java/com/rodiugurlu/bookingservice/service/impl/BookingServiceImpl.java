package com.rodiugurlu.bookingservice.service.impl;

import com.rodiugurlu.common.event.BookingCreatedEvent;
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
    private final KafkaTemplate<String, Object> kafkaTemplate;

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

            seat.setSeatStatus(SeatStatus.LOCKED);
            seatRepository.save(seat);

            BookingCreatedEvent event = new BookingCreatedEvent(seatNumber, userId);
            kafkaTemplate.send("booking-created", event);
            log.info("BookingCreatedEvent Kafka'ya gönderildi: seatNumber={}, userId={}", seatNumber, userId);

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