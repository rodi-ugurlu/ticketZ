package com.rodiugurlu.bookingservice.controller;

import com.rodiugurlu.bookingservice.dto.request.CreateBookingRequest;
import com.rodiugurlu.bookingservice.dto.request.response.DtoSeat;
import com.rodiugurlu.bookingservice.entity.Seat;
import com.rodiugurlu.bookingservice.service.IBookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/booking")
public class BookingController {
    private final IBookingService bookingService;
    @PostMapping("/reserve")
    public ResponseEntity<String> reserveSeat(@RequestBody CreateBookingRequest request) {
        String result = bookingService.createBooking(request.getSeatNumber(), request.getUserId());

        return ResponseEntity.ok(result);
    }
    @GetMapping("/events/{eventId}/seats")
    public ResponseEntity<List<DtoSeat>> getSeats(@PathVariable Long eventId) {

        return ResponseEntity.ok(bookingService.getAllSeats());
    }

}
