package com.rodiugurlu.orderservice.entity;


import com.rodiugurlu.orderservice.enums.OrderStatus;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "orders")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;
    private String seatNumber;

    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    private OrderStatus status;
}