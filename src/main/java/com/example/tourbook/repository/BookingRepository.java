package com.example.tourbook.repository;

import com.example.tourbook.entity.Booking;
import com.example.tourbook.entity.Tour;
import com.example.tourbook.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, String> {

    Page<Booking> findByUser(User user, Pageable pageable);

    Page<Booking> findByTour(Tour tour, Pageable pageable);

    List<Booking> findAndDelByTour(Tour tour);

    boolean existsByUser_Id(Long userId);

    long countByStatus(String status);

    long countByPaymentStatus(String paymentStatus);
}
