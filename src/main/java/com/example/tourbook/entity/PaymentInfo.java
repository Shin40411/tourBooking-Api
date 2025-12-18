package com.example.tourbook.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "payment_info")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PaymentInfo {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(columnDefinition = "CHAR(36)")
    private String id;

    @Enumerated(EnumType.STRING)
    private PaymentMethod method;

    private Double amount;
    private String transactionNo;
    private String orderInfo;
    private String status;
    private LocalDateTime payDate;
    private LocalDateTime refundDate;

    @OneToOne
    @JoinColumn(name = "booking_id")
    private Booking booking;
}
