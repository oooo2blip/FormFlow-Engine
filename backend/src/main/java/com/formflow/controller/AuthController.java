package com.formflow.controller;

import com.formflow.dto.ApiResponse;
import com.formflow.dto.JwtResponse;
import com.formflow.dto.LoginRequest;
import com.formflow.dto.RegisterRequest;
import com.formflow.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<JwtResponse>> authenticateUser(@Valid @RequestBody LoginRequest loginRequest) {
        try {
            JwtResponse jwtResponse = authService.authenticateUser(loginRequest);
            return ResponseEntity.ok(ApiResponse.success("登录成功", jwtResponse));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error("登录失败: " + e.getMessage(), 401));
        }
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<String>> registerUser(@Valid @RequestBody RegisterRequest registerRequest) {
        try {
            authService.registerUser(registerRequest);
            return ResponseEntity.ok(ApiResponse.success("注册成功", null));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error("注册失败: " + e.getMessage(), 400));
        }
    }

    @PostMapping("/init-roles")
    public ResponseEntity<ApiResponse<String>> initRoles() {
        try {
            authService.initRoles();
            return ResponseEntity.ok(ApiResponse.success("角色初始化成功", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error("角色初始化失败: " + e.getMessage(), 500));
        }
    }
}
