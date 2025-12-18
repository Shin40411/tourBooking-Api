package com.example.tourbook.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class BookingListDto {
    private String id;
    private Long userId;
    private Long tourId;
    private Integer quantity;
    private String status;
    private String paymentStatus;
    private LocalDateTime bookingDate;
    private Long contactInfoId;
    private String paymentInfoId;
    private String canceledReason;
}
