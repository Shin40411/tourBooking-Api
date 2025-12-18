package com.example.tourbook.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class BookingStatisticResponse {

    private StatusCount status;
    private PaymentStatusCount paymentStatus;

    @Data
    @AllArgsConstructor
    public static class StatusCount {
        private long NEW;
        private long CONFIRMED;
        private long CANCEL;
    }

    @Data
    @AllArgsConstructor
    public static class PaymentStatusCount {
        private long PAID;
        private long PENDING;
        private long REFUNDED;
    }
}
