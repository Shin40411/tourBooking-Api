package com.example.tourbook.controller;

import com.example.tourbook.dto.ApiResponse;
import com.example.tourbook.dto.TourDto;
import com.example.tourbook.entity.Tour;
import com.example.tourbook.service.TourService;
import com.example.tourbook.util.ResponseUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/tours")
@RequiredArgsConstructor
public class TourController {

    private final TourService tourService;

    @GetMapping
    public ResponseEntity<ApiResponse<ApiResponse.PagedData<Tour>>> getAllTours(
            @RequestParam(required = false) List<Long> locationIds,
            @RequestParam(required = false) List<String> extras,
            @RequestParam(required = false) List<String> includes,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
            @RequestParam(required = false) Double priceMin,
            @RequestParam(required = false) Double priceMax,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        try {
            Page<Tour> tourPage = tourService.getAllTours(
                    locationIds, extras, includes, title,
                    fromDate, toDate, priceMin, priceMax, page - 1, size
            );

            return ResponseUtils.buildPagedResponse(tourPage, page, size, "Lấy danh sách tour thành công");

        } catch (Exception e) {
            return ResponseUtils.buildErrorResponse(e, "Đã xảy ra lỗi khi lấy danh sách tour");
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<Tour> getTour(@PathVariable Long id) {
        Optional<Tour> tour = tourService.getTourById(id);
        return tour.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/includes")
    public ResponseEntity<List<String>> getAllIncludes() {
        return ResponseEntity.ok(tourService.getAllIncludes());
    }

    @GetMapping("/extras")
    public ResponseEntity<List<String>> getAllExtras() {
        return ResponseEntity.ok(tourService.getAllExtras());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Tour> createTour(@RequestBody TourDto dto) {
        Tour createdTour = tourService.createTour(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdTour);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Tour> updateTour(@PathVariable Long id, @RequestBody TourDto dto) {
        Tour updatedTour = tourService.updateTour(id, dto);
        return ResponseEntity.ok(updatedTour);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> deleteTour(@PathVariable Long id) {
        tourService.deleteTour(id);
        return ResponseEntity.ok("Xóa tour thành công");
    }
}
