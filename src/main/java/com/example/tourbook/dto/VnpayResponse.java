package com.example.tourbook.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class VnpayResponse {
    private String paymentUrl;
}
