package com.ecom.web.rest;

import com.ecom.service.AuthService;
import com.ecom.service.dto.*;
import com.ecom.util.AppHelperUtil;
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
     * Reset password with OTP verification.
     */
    @PostMapping("/reset-password")
    public ResponseEntity<Void> resetPassword(@Valid @RequestBody ResetPasswordRequestDTO request) {
        log.debug("REST request to reset password for: {}", request.getEmail());
        authService.resetPassword(request);
        return ResponseEntity.ok().build();
    }

    /**
     * Register user with firstName, lastName, email, password (no authentication required).
     */
    @PostMapping("/register-user")
    public ResponseEntity<Object> registerUser(@Valid @RequestBody RegisterUserRequestDTO request) {
        log.debug("REST request to register user: {}", request.getEmail());
        Object result = authService.registerEcomUser(request); // Use new method
        return com.ecom.util.AppHelperUtil.prepareSuccessResponse(com.ecom.config.Constants.HTTP_OK, result);
    }

    /**
     * Register vendor with firstName, lastName, email, password, companyName, phone (no authentication required).
     */
    @PostMapping("/register-vendor")
    public ResponseEntity<Object> registerEcomVendor(@Valid @RequestBody RegisterVendorRequestDTO request) {
        log.debug("REST request to register vendor: {}", request.getEmail());
        Object result = authService.registerEcomVendor(request);
        return com.ecom.util.AppHelperUtil.prepareSuccessResponse(com.ecom.config.Constants.HTTP_OK, result);
    }

    /**
     * Check if email exists (no authentication required).
     */
    @GetMapping("/check-email")
    public ResponseEntity<Object> checkEmail(@RequestParam("email") String email) {
        boolean exists = authService.isEmailExists(email);
        return AppHelperUtil.prepareSuccessResponse(com.ecom.config.Constants.HTTP_OK, exists);
    }
}
