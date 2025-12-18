package com.example.tourbook.util;

import com.example.tourbook.dto.ApiResponse;
import com.example.tourbook.dto.VnpayRefundResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.data.domain.Page;

public class ResponseUtils {

    public static <T> ResponseEntity<ApiResponse<ApiResponse.PagedData<T>>> buildPagedResponse(
            Page<T> pageData,
            int page,
            int size,
            String message
    ) {
        ApiResponse.PagedData<T> pagedData = new ApiResponse.PagedData<>(
                page,
                size,
                pageData.getTotalElements(),
                pageData.getTotalPages(),
                pageData.getContent()
        );

        ApiResponse<ApiResponse.PagedData<T>> response = new ApiResponse<>(
                HttpStatus.OK.value(),
                message,
                pagedData
        );

        return ResponseEntity.ok(response);
    }

    public static <T> ResponseEntity<ApiResponse<T>> buildSuccessResponse(T data, String message) {
        ApiResponse<T> response = new ApiResponse<>(
                HttpStatus.OK.value(),
                message,
                data
        );

        return ResponseEntity.ok(response);
    }

    public static <T> ResponseEntity<ApiResponse<T>> buildErrorResponse(Exception e, String message) {
        ApiResponse<T> errorResponse = new ApiResponse<>(
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                message + ": " + e.getMessage(),
                null
        );

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
    }

    public static <T> ResponseEntity<ApiResponse<T>> buildErrorResponse2(Exception e) {
        ApiResponse<T> errorResponse = new ApiResponse<>(
                HttpStatus.BAD_REQUEST.value(),
                e.getMessage(), // chỉ lấy message exception
                null
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
    }

    public static ResponseEntity<ApiResponse<VnpayRefundResponse>> buildVnpayRefundResponse(
            VnpayRefundResponse data,
            String message
    ) {
        ApiResponse<VnpayRefundResponse> response = new ApiResponse<>(
                HttpStatus.OK.value(),
                message,
                data
        );

        return ResponseEntity.ok(response);
    }

    public static ResponseEntity<ApiResponse<VnpayRefundResponse>> buildVnpayRefundError(Exception e, String message) {
        ApiResponse<VnpayRefundResponse> response = new ApiResponse<>(
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                message + ": " + e.getMessage(),
                null
        );

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
}

