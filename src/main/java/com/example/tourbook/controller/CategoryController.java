package com.example.tourbook.controller;

import com.example.tourbook.dto.ApiResponse;
import com.example.tourbook.dto.*;
import com.example.tourbook.entity.Category;
import com.example.tourbook.service.CategoryService;
import com.example.tourbook.util.ResponseUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<ApiResponse<CategoryResponse>> create(@RequestBody CategoryDto request) {
        try {
            CategoryResponse response = categoryService.create(request);
            return ResponseEntity.ok(new ApiResponse<>(200, "Tạo danh mục thành công", response));
        } catch (Exception e) {
            return ResponseUtils.buildErrorResponse(e, "Không thể tạo danh mục");
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<CategoryResponse>> update(
            @PathVariable Long id,
            @RequestBody CategoryDto request
    ) {
        try {
            CategoryResponse response = categoryService.update(id, request);
            return ResponseEntity.ok(new ApiResponse<>(200, "Cập nhật danh mục thành công", response));
        } catch (Exception e) {
            return ResponseUtils.buildErrorResponse(e, "Không thể cập nhật danh mục");
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        try {
            categoryService.delete(id);
            return ResponseEntity.ok(new ApiResponse<>(200, "Xóa danh mục thành công", null));
        } catch (Exception e) {
            return ResponseUtils.buildErrorResponse(e, "Không thể xóa danh mục");
        }
    }

    @GetMapping
    public ResponseEntity<ApiResponse<ApiResponse.PagedData<CategoryResponse>>> getAll(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        try {
            Page<CategoryResponse> result = categoryService.getAll(PageRequest.of(page - 1, size));
            return ResponseUtils.buildPagedResponse(result, page, size, "Lấy danh sách danh mục thành công");
        } catch (Exception e) {
            return ResponseUtils.buildErrorResponse(e, "Không thể lấy danh sách danh mục");
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CategoryResponse>> getById(@PathVariable Long id) {
        try {
            CategoryResponse response = categoryService.getById(id);
            return ResponseEntity.ok(new ApiResponse<>(200, "Lấy chi tiết danh mục thành công", response));
        } catch (Exception e) {
            return ResponseUtils.buildErrorResponse(e, "Không thể lấy chi tiết danh mục");
        }
    }
}

