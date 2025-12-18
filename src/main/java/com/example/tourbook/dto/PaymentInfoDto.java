package com.example.tourbook.dto;

import com.example.tourbook.entity.PaymentMethod;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class PaymentInfoDto {
    private PaymentMethod method;
    private Double amount;
    private String status;
    private String transactionNo;
    private String orderInfo;
    private LocalDateTime payDate;
    private LocalDateTime refundDate;
}