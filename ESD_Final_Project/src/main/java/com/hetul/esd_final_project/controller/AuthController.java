package com.hetul.esd_final_project.controller;

import com.hetul.esd_final_project.dto.AuthResponse;
import com.hetul.esd_final_project.dto.CurrentUserResponse;
import com.hetul.esd_final_project.dto.LoginRequest;
import com.hetul.esd_final_project.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/**
 * POST /api/v1/auth/login  - email + password login (public)
 * GET  /api/v1/auth/me     - who am I (any logged-in employee)
 *
 * Google login is handled by Spring Security itself:
 *   GET /oauth2/authorization/google  ->  Google  ->  /login/oauth2/code/google  ->  OAuth2LoginSuccessHandler
 */
@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @GetMapping("/me")
    public ResponseEntity<CurrentUserResponse> me(Authentication authentication) {
        return ResponseEntity.ok(authService.getCurrentUser(authentication.getName()));
    }
}
