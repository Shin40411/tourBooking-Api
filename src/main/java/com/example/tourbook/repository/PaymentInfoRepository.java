package com.example.tourbook.repository;

import com.example.tourbook.entity.PaymentInfo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PaymentInfoRepository extends JpaRepository<PaymentInfo, String> {
    Optional<PaymentInfo> findByBookingId(String bookingId);
}