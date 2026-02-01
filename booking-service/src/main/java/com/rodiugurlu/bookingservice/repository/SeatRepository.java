package com.rodiugurlu.bookingservice.repository;

import com.rodiugurlu.bookingservice.entity.Seat;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SeatRepository extends JpaRepository<Seat,Long> {
    Optional<Seat> findBySeatNumber(String seatNumber);
}
