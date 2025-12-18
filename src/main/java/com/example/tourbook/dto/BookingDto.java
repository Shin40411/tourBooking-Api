package com.example.tourbook.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BookingDto {
    private Long userId;
    private Long tourId;
    private int quantity;

    private ContactInfoDto contact;
    private PaymentInfoDto payment;
}


