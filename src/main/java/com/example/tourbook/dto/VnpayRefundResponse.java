package com.example.tourbook.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class VnpayRefundResponse {
    private String vnpResponseCode;
    private String vnpMessage;
    private String vnpTransactionStatus;
}
