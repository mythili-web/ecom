package com.ecom.service;

import com.ecom.domain.OtpVerification;
import com.ecom.domain.User;
import com.ecom.domain.UserProfile;
import com.ecom.domain.enumeration.OtpPurpose;
import com.ecom.domain.enumeration.OtpType;
import com.ecom.repository.OtpVerificationRepository;
import com.ecom.service.UserService;
import com.ecom.service.dto.RegisterUserRequestDTO;
import com.ecom.service.dto.ResetPasswordRequestDTO;
import com.ecom.service.dto.SendOtpRequestDTO;
import com.ecom.service.dto.UserProfileDTO;
import com.ecom.service.dto.VerifyOtpRequestDTO;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    @Autowired
    private OtpVerificationRepository otpVerificationRepository;

    @Autowired
    private UserService userService;

    @Autowired
    private OtpVerificationService otpVerificationService;

    @Autowired
    private UserProfileService userProfileService;

    @Autowired
    private MailService mailService;

    private static final int OTP_LENGTH = 6;
    private static final int OTP_EXPIRY_MINUTES = 10;
    private static final int MAX_ATTEMPTS = 5;

    public void registerUser(RegisterUserRequestDTO request) {
        // TODO: Check if user exists, then create user
        User user = new User();
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setEmail(request.getEmail());
        user.setPassword(request.getPassword()); // Should be encoded
        user.setActivated(true);
        userService.createUser(new com.ecom.service.dto.AdminUserDTO(user));
    }

    public void resetPassword(ResetPasswordRequestDTO request) {
        // TODO: Find user and reset password
        userService.completePasswordReset(request.getPassword(), request.getEmail());
    }

    public Object registerEcomUser(RegisterUserRequestDTO request) {
        // Null checks using Optional
        Optional<String> emailOpt = Optional.ofNullable(request.getEmail());
        if (emailOpt.isEmpty() || request.getFirstName() == null || request.getLastName() == null || request.getPassword() == null) {
            return "Missing required fields";
        }
        // Check if user already exists
        Optional<User> existingUser = userService.findOneByEmailIgnoreCase(request.getEmail());
        if (existingUser.isPresent()) {
            return "User already exists";
        }
        User user = new User();
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setLogin(request.getEmail());
        user.setEmail(request.getEmail());
        user.setPassword(request.getPassword()); // Should be encoded
        user.setActivated(true);
        userService.createUser(new com.ecom.service.dto.AdminUserDTO(user));
        // Create and persist UserProfile
        UserProfile userProfile = new UserProfile();
        userProfile.setUser(user);
        userProfile.setCreatedDate(java.time.Instant.now());
        userProfile.setIsActive(true);
        userProfile.setIsEmailVerified(true);
        UserProfileDTO userProfileDTO = new UserProfileDTO();
        userProfileDTO.setIsActive(userProfile.getIsActive());
        userProfileDTO.setIsEmailVerified(userProfile.getIsEmailVerified());
        userProfileDTO.setLastLoginAt(userProfile.getCreatedDate());
        // Set other fields as needed
        userProfileService.save(userProfileDTO);
        // Send activation email using the new template
        mailService.sendEcomUserAccountActivationEmail(user);
        return "User and profile registered successfully";
    }

    /**
     * Check if a user exists by email.
     */
    public boolean isEmailExists(String email) {
        return userService.findOneByEmailIgnoreCase(email).isPresent();
    }
}
