package com.example.tourbook.service;

import com.example.tourbook.entity.Location;
import com.example.tourbook.repository.LocationRepository;
import com.example.tourbook.repository.TourRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class LocationService {

    private final LocationRepository locationRepository;
    private final TourRepository tourRepository;

    public Page<Location> getAll(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return locationRepository.findAll(pageable);
    }

    public Optional<Location> getById(Long id) {
        return locationRepository.findById(id);
    }

    public Location create(Location location) {
        return locationRepository.save(location);
    }

    public Location update(Long id, Location location) {
        return locationRepository.findById(id)
                .map(existing -> {
                    existing.setName(location.getName());
                    return locationRepository.save(existing);
                })
                .orElseThrow(() -> new RuntimeException("Location not found"));
    }

    public void delete(Long id) {
        if (!locationRepository.existsById(id)) {
            throw new IllegalArgumentException("Location không tồn tại với ID: " + id);
        }

        if (tourRepository.existsByLocationId(id)) {
            throw new IllegalStateException("Dữ liệu địa điểm này đang được sử dụng và không thể xóa.");
        }

        locationRepository.deleteById(id);
    }
}
