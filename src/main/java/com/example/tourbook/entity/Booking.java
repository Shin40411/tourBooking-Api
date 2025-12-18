package com.example.tourbook.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "bookings")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(columnDefinition = "CHAR(36)")
    private String id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = true)
    private User user;

    @ManyToOne
    @JoinColumn(name = "tour_id", nullable = false)
    private Tour tour;

    private Integer quantity;

    private String status;

    private String paymentStatus;

    private LocalDateTime bookingDate;

    @OneToOne(mappedBy = "booking", cascade = CascadeType.ALL)
    private ContactInfo contactInfo;

    @OneToOne(mappedBy = "booking", cascade = CascadeType.ALL)
    private PaymentInfo paymentInfo;

    private String cancelReason;
}
