package com.rodiugurlu.bookingservice.service;

import com.rodiugurlu.bookingservice.dto.request.CreateBookingRequest;
import com.rodiugurlu.bookingservice.dto.request.response.DtoBooking;
import com.rodiugurlu.bookingservice.dto.request.response.DtoSeat;

import java.util.List;

public interface IBookingService {
    String createBooking(String seatNumber, Long userId);
    List<DtoSeat> getAllSeats();

}
