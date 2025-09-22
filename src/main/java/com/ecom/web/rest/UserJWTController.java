package com.ecom.web.rest;

import com.ecom.config.Constants;
import com.ecom.domain.User;
import com.ecom.domain.UserProfile;
import com.ecom.repository.UserProfileRepository;
import com.ecom.repository.UserRepository;
import com.ecom.repository.UserRoleRepository;
import com.ecom.repository.VendorRepository;
import com.ecom.security.jwt.JWTFilter;
import com.ecom.security.jwt.TokenProvider;
import com.ecom.web.rest.vm.LoginVM;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import javax.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controller to authenticate users.
 */
@RestController
@RequestMapping("/api")
public class UserJWTController {

    private final TokenProvider tokenProvider;

    private final AuthenticationManagerBuilder authenticationManagerBuilder;

    private final UserRepository userRepository;

    private final UserProfileRepository userProfileRepository;

    private final UserRoleRepository userRoleRepository;

    private final VendorRepository vendorRepository;

    public UserJWTController(
        TokenProvider tokenProvider,
        AuthenticationManagerBuilder authenticationManagerBuilder,
        UserRepository userRepository,
        UserProfileRepository userProfileRepository,
        UserRoleRepository userRoleRepository,
        VendorRepository vendorRepository
    ) {
        this.tokenProvider = tokenProvider;
        this.authenticationManagerBuilder = authenticationManagerBuilder;
        this.userRepository = userRepository;
        this.userProfileRepository = userProfileRepository;
        this.userRoleRepository = userRoleRepository;
        this.vendorRepository = vendorRepository;
    }

    @PostMapping("/authenticate")
    public ResponseEntity<JWTToken> authorize(@Valid @RequestBody LoginVM loginVM) {
        UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(
            loginVM.getUsername(),
            loginVM.getPassword()
        );

        Authentication authentication = authenticationManagerBuilder.getObject().authenticate(authenticationToken);
        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = tokenProvider.createToken(authentication, loginVM.isRememberMe());
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.add(JWTFilter.AUTHORIZATION_HEADER, "Bearer " + jwt);
        return new ResponseEntity<>(new JWTToken(jwt), httpHeaders, HttpStatus.OK);
    }

    /**
     * Get business roles for a user, handling both default JHipster users and
     * business users. Default users (admin, user) use Spring Security authorities
     * as business roles. Business users use database roles from UserRole table.
     */
    private List<String> getBusinessRolesForUser(String username, Authentication authentication) {
        // Check if this is a default JHipster user
        if ("admin".equals(username) || "user".equals(username)) {
            // Default user - use Spring Security authorities as business roles.
            // ROLE_ADMIN -> ADMIN && ROLE_USER -> USER
            return authentication
                .getAuthorities()
                .stream()
                .map(auth -> auth.getAuthority().replace("ROLE_", ""))
                .collect(Collectors.toList());
        } else {
            // Business user - get roles from database
            UserProfile userProfile = userProfileRepository
                .findByUserLoginIgnoreCase(username)
                .orElseThrow(() -> new RuntimeException(Constants.USER_NOT_ACTIVATED_MSG));

            // Check UserProfile.is_active = true
            if (!Boolean.TRUE.equals(userProfile.getIsActive())) {
                throw new RuntimeException(Constants.USER_NOT_ACTIVATED_MSG);
            }

            // Get active UserRoles for the user
            var userRoles = userRoleRepository.findByUserAndIsActiveTrue(userProfile);

            List<String> roleCodes = new ArrayList<>();

            // Add user authorities as string values
            roleCodes.addAll(authentication.getAuthorities().stream().map(auth -> auth.getAuthority()).collect(Collectors.toList()));

            // Add database role codes
            roleCodes.addAll(userRoles.stream().map(userRole -> userRole.getRole().getCode()).collect(Collectors.toList()));

            return roleCodes;
        }
    }

    @PostMapping("/vendor/signin")
    public ResponseEntity<JWTToken> vendorSignin(@Valid @RequestBody LoginVM loginVM) {
        // First authenticate the user
        UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(
            loginVM.getUsername(),
            loginVM.getPassword()
        );

        Authentication authentication = authenticationManagerBuilder.getObject().authenticate(authenticationToken);
        SecurityContextHolder.getContext().setAuthentication(authentication);

        // Get the authenticated user
        User user = userRepository
            .findOneByLogin(loginVM.getUsername())
            .orElseThrow(() -> new RuntimeException(Constants.USER_NOT_FOUND_MSG));

        // Check User.activated = true
        if (!user.isActivated()) {
            throw new RuntimeException(Constants.USER_NOT_ACTIVATED_MSG);
        }

        // Get business roles (handles both default and business users)
        List<String> businessRoles = getBusinessRolesForUser(loginVM.getUsername(), authentication);

        // For business users, validate vendor-specific requirements
        /*if (!"admin".equals(loginVM.getUsername()) && !"user".equals(loginVM.getUsername())) {
            // Check if user has VENDOR role
            boolean hasVendorRole = businessRoles.contains(Constants.ROLE_CODE_VENDOR);

            // Check that businessRoles contains ROLE_USER or ROLE_ADMIN
            boolean hasRequiredRole = businessRoles.contains(Constants.ROLE_USER) || businessRoles.contains(Constants.ROLE_ADMIN);
            if (!hasRequiredRole) {
                throw new RuntimeException(Constants.USER_INSUFFICIENT_ROLE_MSG);
            }

            if (!hasVendorRole || !hasRequiredRole) {
                throw new RuntimeException(Constants.USER_INSUFFICIENT_ROLE_MSG);
            }

            if(!businessRoles.contains(Constants.ROLE_ADMIN)) {
            	// Find active vendor - assuming vendor email matches user email
                vendorRepository
                    .findByEmailIgnoreCase(loginVM.getUsername())
                    .filter(v -> Boolean.TRUE.equals(v.getIsActive()))
                    .orElseThrow(() -> new RuntimeException(Constants.USER_NOT_ACTIVATED_MSG));
            }
            
        } */

        // All checks passed, generate token with business roles
        String jwt = tokenProvider.createTokenWithBusinessRoles(authentication, businessRoles, loginVM.isRememberMe());
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.add(JWTFilter.AUTHORIZATION_HEADER, "Bearer " + jwt);
        return new ResponseEntity<>(new JWTToken(jwt), httpHeaders, HttpStatus.OK);
    }

    @PostMapping("/user/signin")
    public ResponseEntity<JWTToken> userSignin(@Valid @RequestBody LoginVM loginVM) {
        // First authenticate the user
        UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(
            loginVM.getUsername(),
            loginVM.getPassword()
        );

        Authentication authentication = authenticationManagerBuilder.getObject().authenticate(authenticationToken);
        SecurityContextHolder.getContext().setAuthentication(authentication);

        // Get the authenticated user
        User user = userRepository
            .findOneByLogin(loginVM.getUsername())
            .orElseThrow(() -> new RuntimeException(Constants.USER_NOT_FOUND_MSG));

        // Check User.activated = true
        if (!user.isActivated()) {
            throw new RuntimeException(Constants.USER_NOT_ACTIVATED_MSG);
        }

        // Get business roles (handles both default and business users)
        List<String> businessRoles = getBusinessRolesForUser(loginVM.getUsername(), authentication);

        // For business users, validate user-specific requirements
        if (!"admin".equals(loginVM.getUsername()) && !"user".equals(loginVM.getUsername())) {
            // Check if user has USER role
            boolean hasUserRole = businessRoles.contains(Constants.ROLE_USER);
            // Check if user has CUSTOMER role
            boolean hasCustomerRole = businessRoles.contains(Constants.ROLE_CODE_CUSTOMER);

            if (!hasUserRole || !hasCustomerRole) {
                throw new RuntimeException(Constants.USER_INSUFFICIENT_ROLE_MSG);
            }
        }

        // All checks passed, generate token with business roles
        String jwt = tokenProvider.createTokenWithBusinessRoles(authentication, businessRoles, loginVM.isRememberMe());
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.add(JWTFilter.AUTHORIZATION_HEADER, "Bearer " + jwt);
        return new ResponseEntity<>(new JWTToken(jwt), httpHeaders, HttpStatus.OK);
    }

    /**
     * Object to return as body in JWT Authentication.
     */
    static class JWTToken {

        private String idToken;

        JWTToken(String idToken) {
            this.idToken = idToken;
        }

        @JsonProperty("id_token")
        String getIdToken() {
            return idToken;
        }

        void setIdToken(String idToken) {
            this.idToken = idToken;
        }
    }
}
