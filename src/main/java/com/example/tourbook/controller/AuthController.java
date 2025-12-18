package com.example.tourbook.controller;

import com.example.tourbook.dto.ApiResponse;
import com.example.tourbook.entity.User;
import com.example.tourbook.security.JwtUtil;
import com.example.tourbook.service.UserService;
import com.example.tourbook.util.ResponseUtils;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {
        try {
            User user = userService.registerUser(
                    request.getUsername(),
                    request.getPassword(),
                    request.getEmail(),
                    request.getPhone()
            );

            return ResponseUtils.buildSuccessResponse(user, "Đăng ký thành công");

        } catch (Exception e) {
            return ResponseUtils.buildErrorResponse2(e);
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        User user = userService.findByUsername(request.getUsername())
                .orElse(null);

        if (user == null) {
            return ResponseEntity.badRequest().body("User không tồn tại");
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            return ResponseEntity.badRequest().body("Sai mật khẩu");
        }

        String token = jwtUtil.generateToken(user.getUsername(), user.getRole());
        return ResponseEntity.ok(new LoginResponse(token, user.getId(), user.getUsername(), user.getRole().name()));
    }

    @Setter
    @Getter
    public static class RegisterRequest {
        private String username;
        private String password;
        private String email;
        private String phone;
    }

    @Setter
    @Getter
    public static class LoginRequest {
        private String username;
        private String password;
    }

    public record LoginResponse(String token, Long id, String username, String role) {
    }
}
