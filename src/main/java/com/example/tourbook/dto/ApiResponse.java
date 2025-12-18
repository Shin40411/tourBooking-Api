package com.example.tourbook.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApiResponse<T> {
    private int statusCode;
    private String message;
    private T data;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PagedData<T> {
        private int pageNumber;
        private int pageSize;
        private long totalRecord;
        private int totalPages;
        private List<T> items;
    }
}
