package com.ecom.web.rest;

import com.ecom.config.Constants;
import com.ecom.service.AuthService;
import com.ecom.service.dto.*;
import javax.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for authentication flows (Sign In, Sign Up, OTP, Password Reset).
 */
@RestController
@RequestMapping("/api/auth")
public class AuthResource {

    private final Logger log = LoggerFactory.getLogger(AuthResource.class);

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final AuthService authService;

    public AuthResource(AuthService authService) {
        this.authService = authService;
    }

    /**
     * Register user with OTP verification.
     */
    @PostMapping("/register")
    public ResponseEntity<Void> register(@Valid @RequestBody RegisterUserRequestDTO request) {
        log.debug("REST request to register user: {}", request.getEmail());
        authService.registerUser(request);
        return ResponseEntity.ok().build();
    }

    /**
     * Reset password with OTP verification.
     */
    @PostMapping("/reset-password")
    public ResponseEntity<Void> resetPassword(@Valid @RequestBody ResetPasswordRequestDTO request) {
        log.debug("REST request to reset password for: {}", request.getEmail());
        authService.resetPassword(request);
        return ResponseEntity.ok().build();
    }
}
