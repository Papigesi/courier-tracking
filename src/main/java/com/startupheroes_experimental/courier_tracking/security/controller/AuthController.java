package com.startupheroes_experimental.courier_tracking.security.controller;

import com.startupheroes_experimental.courier_tracking.security.dto.LoginRequest;
import com.startupheroes_experimental.courier_tracking.security.dto.LoginResponse;
import com.startupheroes_experimental.courier_tracking.security.jwt.JwtService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthController(AuthenticationManager authenticationManager, JwtService jwtService) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {

        Authentication authentication;

        try {
            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.username(),
                            request.password()
                    )
            );
        } catch (BadCredentialsException | AccountStatusException ex) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        boolean monitoringAccount = authentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_MONITORING"));

        if (monitoringAccount) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        String token = jwtService.generateToken(authentication);

        return ResponseEntity.ok(new LoginResponse(
                        token,
                        "Bearer",
                        jwtService.getExpiration()
                )
        );
    }
}