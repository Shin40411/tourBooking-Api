package com.example.tourbook.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
public class CategoryDto {
    private String name;
    private String country;
    private List<Long> locationIds;
}

