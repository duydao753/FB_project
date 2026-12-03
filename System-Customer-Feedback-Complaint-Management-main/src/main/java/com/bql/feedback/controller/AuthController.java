package com.bql.feedback.controller;

import com.bql.feedback.dto.ChangePasswordRequestDto;
import com.bql.feedback.dto.LoginRequestDto;
import com.bql.feedback.dto.LoginResponseDto;
import com.bql.feedback.dto.RegisterRequestDto;
import com.bql.feedback.security.SecurityUtils;
import com.bql.feedback.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

// Chức năng xác thực tài khoản (đăng ký, đăng nhập, đổi mật khẩu)
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // Đăng ký tài khoản cư dân mới
    @PostMapping("/register")
    public ResponseEntity<LoginResponseDto> register(@RequestBody RegisterRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.registerCustomer(request));
    }

    // Đăng nhập và cấp token JWT
    @PostMapping("/login")
    public ResponseEntity<LoginResponseDto> login(@RequestBody LoginRequestDto request) {
        return ResponseEntity.ok(authService.login(request));
    }

    // Đổi mật khẩu cho người dùng đang đăng nhập
    @PostMapping("/change-password")
    public ResponseEntity<Map<String, String>> changePassword(@Valid @RequestBody ChangePasswordRequestDto request) {
        authService.changePassword(SecurityUtils.currentUser().accountId(), request);
        return ResponseEntity.ok(Map.of("message", "Đổi mật khẩu thành công"));
    }
}
