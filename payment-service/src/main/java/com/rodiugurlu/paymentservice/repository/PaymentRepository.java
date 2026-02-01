package com.rodiugurlu.paymentservice.repository;

import com.rodiugurlu.paymentservice.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRepository extends JpaRepository<Payment,Long> {
}
