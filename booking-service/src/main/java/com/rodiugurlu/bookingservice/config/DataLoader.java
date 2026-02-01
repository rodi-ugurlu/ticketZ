package com.rodiugurlu.bookingservice.config;



import com.rodiugurlu.bookingservice.entity.Seat;
import com.rodiugurlu.bookingservice.enums.SeatStatus;
import com.rodiugurlu.bookingservice.repository.SeatRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataLoader implements CommandLineRunner {

    private final SeatRepository seatRepository;

    @Override
    public void run(String... args) throws Exception {
        // Eğer veritabanı boşsa A1 ve A2 koltuklarını ekle
        if (seatRepository.count() == 0) {
            seatRepository.save(Seat.builder().seatNumber("A1").seatStatus(SeatStatus.AVAILABLE).build());
            seatRepository.save(Seat.builder().seatNumber("A2").seatStatus(SeatStatus.AVAILABLE).build());
            seatRepository.save(Seat.builder().seatNumber("A3").seatStatus(SeatStatus.AVAILABLE).build());
            seatRepository.save(Seat.builder().seatNumber("B1").seatStatus(SeatStatus.AVAILABLE).build());
            seatRepository.save(Seat.builder().seatNumber("B5").seatStatus(SeatStatus.AVAILABLE).build());

            System.out.println("--- DEMO VERİLERİ YÜKLENDİ: A1 ve A2 Koltukları Hazır ---");
        }
    }
}