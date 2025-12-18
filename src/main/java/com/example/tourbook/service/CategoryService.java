package com.example.tourbook.service;

import com.example.tourbook.dto.*;
import com.example.tourbook.entity.Category;
import com.example.tourbook.entity.Location;
import com.example.tourbook.repository.CategoryRepository;
import com.example.tourbook.repository.LocationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final LocationRepository locationRepository;

    public CategoryResponse create(CategoryDto request) {
        List<Location> locations = locationRepository.findAllById(request.getLocationIds());

        Category category = Category.builder()
                .name(request.getName())
                .country(request.getCountry())
                .locations(locations)
                .build();

        categoryRepository.save(category);

        return mapToResponse(category);
    }

    public CategoryResponse update(Long id, CategoryDto request) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new IllegalStateException("Không tìm thấy danh mục có ID: " + id));

        category.setName(request.getName());
        category.setCountry(request.getCountry());

        if (request.getLocationIds() != null) {
            List<Location> locations = locationRepository.findAllById(request.getLocationIds());
            category.setLocations(locations);
        }

        categoryRepository.save(category);

        return mapToResponse(category);
    }

    public void delete(Long id) {
        if (!categoryRepository.existsById(id)) {
            throw new IllegalStateException("Không tìm thấy danh mục có ID: " + id);
        }
        categoryRepository.deleteById(id);
    }

    public Page<CategoryResponse> getAll(Pageable pageable) {
        Page<Category> page = categoryRepository.findAll(pageable);
        return page.map(this::mapToResponse);
    }

    public CategoryResponse getById(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new IllegalStateException("Không tìm thấy danh mục có ID: " + id));
        return mapToResponse(category);
    }

    private CategoryResponse mapToResponse(Category category) {
        List<LocationDto> locDtos = Optional.ofNullable(category.getLocations())
                .orElse(List.of())
                .stream()
                .map(l -> LocationDto.builder().id(l.getId()).name(l.getName()).build())
                .toList();

        return CategoryResponse.builder()
                .id(category.getId())
                .name(category.getName())
                .country(category.getCountry())
                .locations(locDtos)
                .build();
    }
}
