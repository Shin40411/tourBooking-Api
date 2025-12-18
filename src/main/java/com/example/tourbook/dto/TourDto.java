package com.example.tourbook.dto;

import lombok.Data;
import java.time.LocalDate;
import java.util.List;

@Data
public class TourDto {
    private String tourCode;
    private String title;
    private String description;
    private String duration;
    private double price;
    private int slots;
    private LocalDate date;
    private String image;
    private List<Long> locationIds;
    private List<String> includes;
    private List<String> extras;
}
