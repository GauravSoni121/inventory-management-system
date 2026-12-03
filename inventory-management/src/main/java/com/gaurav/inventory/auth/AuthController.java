package com.gaurav.inventory.auth;

import com.gaurav.inventory.auth.dto.AuthResponse;
import com.gaurav.inventory.auth.dto.LoginRequest;
import com.gaurav.inventory.auth.dto.RegisterRequest;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register-admin")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse registerFirstAdmin(
            @Valid @RequestBody RegisterRequest request
    ) {
        return authService.registerFirstAdmin(request);
    }

    @PostMapping("/login")
    public AuthResponse login(
            @Valid @RequestBody LoginRequest request
    ) {
        return authService.login(request);
    }

    @PostMapping("/users")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse createUser(
            @Valid @RequestBody RegisterRequest request
    ) {
        return authService.createUser(request);
    }
}