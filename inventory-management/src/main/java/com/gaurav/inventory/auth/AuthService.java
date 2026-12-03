package com.gaurav.inventory.auth;

import com.gaurav.inventory.auth.dto.*;
import com.gaurav.inventory.auth.entity.AppUser;
import com.gaurav.inventory.auth.entity.Role;
import com.gaurav.inventory.auth.repository.AppUserRepository;
import com.gaurav.inventory.security.JwtService;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {

    private final AppUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            AppUserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse registerFirstAdmin(RegisterRequest request) {

        if (userRepository.count() > 0) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Admin already exists. Ask an existing admin to create users."
            );
        }

        AppUser user = createUser(request, Role.ROLE_ADMIN);
        return createResponse(user);
    }

    @Transactional
    public AuthResponse createUser(RegisterRequest request) {

        if (request.role() == Role.ROLE_ADMIN) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Additional ADMIN creation is disabled in this endpoint"
            );
        }

        AppUser user = createUser(request, request.role());
        return createResponse(user);
    }

    public AuthResponse login(LoginRequest request) {

        AppUser user = userRepository.findByUsername(request.username())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Invalid username or password"
                ));

        if (!passwordEncoder.matches(
                request.password(),
                user.getPassword()
        )) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid username or password"
            );
        }

        return createResponse(user);
    }

    private AppUser createUser(RegisterRequest request, Role role) {

        if (userRepository.existsByUsername(request.username())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Username already exists"
            );
        }

        AppUser user = new AppUser(
                request.username(),
                passwordEncoder.encode(request.password()),
                role
        );

        return userRepository.save(user);
    }

    private AuthResponse createResponse(AppUser user) {

        String token = jwtService.generateToken(
                user.getUsername(),
                user.getRole().name()
        );

        return new AuthResponse(
                user.getUsername(),
                user.getRole().name(),
                token
        );
    }
}