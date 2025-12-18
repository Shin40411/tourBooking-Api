package com.example.tourbook.repository;

import com.example.tourbook.entity.ContactInfo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ContactInfoRepository extends JpaRepository<ContactInfo, String> {
    Optional<ContactInfo> findByBookingId(String bookingId);
}

