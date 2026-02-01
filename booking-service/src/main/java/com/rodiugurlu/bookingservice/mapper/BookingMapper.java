package com.rodiugurlu.bookingservice.mapper;

import com.rodiugurlu.bookingservice.dto.request.response.DtoBooking;
import com.rodiugurlu.bookingservice.dto.request.response.DtoSeat;
import com.rodiugurlu.bookingservice.entity.Seat;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface BookingMapper {
    List<DtoSeat> entityListToDtoList(List<Seat> seatList);
}
