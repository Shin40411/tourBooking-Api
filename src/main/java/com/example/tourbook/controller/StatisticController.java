package com.example.tourbook.controller;

import com.example.tourbook.dto.BookingStatisticResponse;
import com.example.tourbook.repository.BookingRepository;
import com.example.tourbook.repository.TourRepository;
import com.example.tourbook.service.BookingService;
import com.example.tourbook.service.TourService;
import com.example.tourbook.util.ResponseUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/statistic")
@RequiredArgsConstructor
public class StatisticController {
    private final BookingService bookingService;
    private final TourService tourService;
    private final BookingRepository bookingRepository;
    private final TourRepository tourRepository;

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/tour/booking")
    public ResponseEntity<?> getStatisticTourBooking() {
        try {
            BookingStatisticResponse data = bookingService.getBookingStatistic();
            return ResponseUtils.buildSuccessResponse(data, "Lấy thống kê booking thành công");
        } catch (Exception e) {
            return ResponseUtils.buildErrorResponse2(e);
        }
    }
}
