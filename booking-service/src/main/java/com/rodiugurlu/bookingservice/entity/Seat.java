package com.rodiugurlu.bookingservice.entity;
import com.rodiugurlu.bookingservice.enums.SeatStatus;
import jakarta.persistence.*;
import lombok.*;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class Seat {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String seatNumber;

    @Enumerated(EnumType.STRING)
    private SeatStatus seatStatus;


}
