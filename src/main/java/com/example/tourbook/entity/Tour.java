package com.example.tourbook.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "tours")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Tour {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false)
    private String tourCode;
    private String title;
    private Double price;
    @Lob
    @Column(columnDefinition = "LONGTEXT")
    private String description;
    private String duration;
    private Integer slots;
    private LocalDate date;
    private String image;
    @ElementCollection
    private List<String> includes;
    @ElementCollection
    private List<String> extras;
    @ManyToMany
    @JoinTable(name = "tour_locations", joinColumns = @JoinColumn(name = "tour_id"), inverseJoinColumns = @JoinColumn(name = "location_id"))
    private List<Location> locations;
}
