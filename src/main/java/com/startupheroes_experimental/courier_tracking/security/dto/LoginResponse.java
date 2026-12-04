package com.startupheroes_experimental.courier_tracking.security.dto;

public record LoginResponse(
        String accessToken,
        String tokenType,
        long expiresIn
) {}