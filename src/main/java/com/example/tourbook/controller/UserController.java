package com.example.tourbook.controller;

import com.example.tourbook.dto.ApiResponse;
import com.example.tourbook.entity.Role;
import com.example.tourbook.entity.User;
import com.example.tourbook.service.UserService;
import com.example.tourbook.util.ResponseUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor

public class UserController {

    private final UserService userService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<ApiResponse.PagedData<User>>> getAllUsers(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Role role
    ) {
        try {
            Page<User> userPage = userService.findAll(page - 1, size, role);
            return ResponseUtils.buildPagedResponse(userPage, page, size, "Lấy danh sách người dùng thành công");
        } catch (Exception e) {
            return ResponseUtils.buildErrorResponse(e, "Đã xảy ra lỗi khi lấy danh sách người dùng");
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<User> getUserById(@PathVariable Long id) {
        return userService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<User>> createUser(@RequestBody User user) {
        try {
            User created = userService.registerUser(
                    user.getUsername(),
                    user.getPassword(),
                    user.getEmail(),
                    user.getPhone()
            );
            return ResponseUtils.buildSuccessResponse(created, "Tạo tài khoản thành công");
        } catch (Exception e) {
            return ResponseUtils.buildErrorResponse2(e);
        }
    }

    @PostMapping("/create")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<User>> createUserAdmin(@RequestBody User user) {
        try {
            User created = userService.createUser(
                    user.getUsername(),
                    user.getPassword(),
                    user.getEmail(),
                    user.getPhone(),
                    user.getRole()
            );
            return ResponseUtils.buildSuccessResponse(created, "Tạo tài khoản thành công");
        } catch (Exception e) {
            return ResponseUtils.buildErrorResponse2(e);
        }
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<User> updateUser(@PathVariable Long id, @RequestBody User updatedUser) {
        return userService.updateUser(id, updatedUser)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> deleteUser(@PathVariable Long id) {
        try {
            userService.deleteUser(id);
            return ResponseEntity.ok("Xóa người dùng thành công");
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
}