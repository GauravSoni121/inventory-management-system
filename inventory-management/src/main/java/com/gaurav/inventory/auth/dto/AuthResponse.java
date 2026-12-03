package com.gaurav.inventory.auth.dto;

public record AuthResponse(
        String username,
        String role,
        String token

) {
}