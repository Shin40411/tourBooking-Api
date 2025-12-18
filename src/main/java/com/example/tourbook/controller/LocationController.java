package com.example.tourbook.controller;

import com.example.tourbook.dto.ApiResponse;
import com.example.tourbook.entity.Location;
import com.example.tourbook.service.LocationService;
import com.example.tourbook.util.ResponseUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/locations")
@RequiredArgsConstructor
public class LocationController {

    private final LocationService locationService;

    @GetMapping
    public ResponseEntity<ApiResponse<ApiResponse.PagedData<Location>>> getAll(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Page<Location> locationPage = locationService.getAll(page - 1, size);
            return ResponseUtils.buildPagedResponse(locationPage, page, size, "Lấy danh sách địa điểm thành công");

        } catch (Exception e) {
            return ResponseUtils.buildErrorResponse(e, "Đã xảy ra lỗi khi lấy danh sách địa điểm");
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<Location> getById(@PathVariable Long id) {
        return locationService.getById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Location create(@RequestBody Location location) {
        return locationService.create(location);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Location> update(@PathVariable Long id, @RequestBody Location location) {
        try {
            return ResponseEntity.ok(locationService.update(id, location));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> delete(@PathVariable Long id) {
        try {
            locationService.delete(id);
            return ResponseEntity.ok("Xóa location thành công");
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
}
