package com.ecom.web.rest;

import com.ecom.config.Constants;
import com.ecom.domain.User;
import com.ecom.domain.UserProfile;
import com.ecom.domain.UserRole;
import com.ecom.domain.Vendor;
import com.ecom.repository.RoleRepository;
import com.ecom.repository.UserProfileRepository;
import com.ecom.repository.UserRepository;
import com.ecom.repository.UserRoleRepository;
import com.ecom.repository.VendorRepository;
import com.ecom.security.jwt.JWTFilter;
import com.ecom.security.jwt.TokenProvider;
import com.ecom.web.rest.vm.LoginVM;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Optional;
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

    private final RoleRepository roleRepository;

    public UserJWTController(
        TokenProvider tokenProvider,
        AuthenticationManagerBuilder authenticationManagerBuilder,
        UserRepository userRepository,
        UserProfileRepository userProfileRepository,
        UserRoleRepository userRoleRepository,
        VendorRepository vendorRepository,
        RoleRepository roleRepository
    ) {
        this.tokenProvider = tokenProvider;
        this.authenticationManagerBuilder = authenticationManagerBuilder;
        this.userRepository = userRepository;
        this.userProfileRepository = userProfileRepository;
        this.userRoleRepository = userRoleRepository;
        this.vendorRepository = vendorRepository;
        this.roleRepository = roleRepository;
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

        // Get UserProfile
        UserProfile userProfile = userProfileRepository
            .findByUserLoginIgnoreCase(loginVM.getUsername())
            .orElseThrow(() -> new RuntimeException(Constants.USER_PROFILE_NOT_FOUND_MSG));

        // Check UserProfile.is_active = true
        if (!Boolean.TRUE.equals(userProfile.getIsActive())) {
            throw new RuntimeException(Constants.USER_PROFILE_NOT_ACTIVE_MSG);
        }

        // Get active UserRoles for the user
        var userRoles = userRoleRepository.findByUserAndIsActiveTrue(userProfile);

        // Check if user has VENDOR role
        boolean hasVendorRole = userRoles.stream().anyMatch(userRole -> Constants.ROLE_CODE_VENDOR.equals(userRole.getRole().getCode()));

        // Check if user has ADMIN role
        boolean hasAdminRole = userRoles.stream().anyMatch(userRole -> Constants.ROLE_CODE_ADMIN.equals(userRole.getRole().getCode()));

        if (!hasVendorRole && !hasAdminRole) {
            throw new RuntimeException(Constants.USER_INSUFFICIENT_ROLE_MSG);
        }

        // Find active vendor - assuming vendor email matches user email
        Vendor vendor = vendorRepository
            .findByEmailIgnoreCase(loginVM.getUsername())
            .filter(v -> Boolean.TRUE.equals(v.getIsActive()))
            .orElseThrow(() -> new RuntimeException(Constants.VENDOR_NOT_FOUND_MSG));

        // All checks passed, generate token
        String jwt = tokenProvider.createToken(authentication, loginVM.isRememberMe());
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
