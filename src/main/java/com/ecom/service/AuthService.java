package com.ecom.service;

import com.ecom.domain.OtpVerification;
import com.ecom.domain.User;
import com.ecom.domain.enumeration.OtpPurpose;
import com.ecom.domain.enumeration.OtpType;
import com.ecom.repository.OtpVerificationRepository;
import com.ecom.service.UserService;
import com.ecom.service.dto.RegisterUserRequestDTO;
import com.ecom.service.dto.ResetPasswordRequestDTO;
import com.ecom.service.dto.SendOtpRequestDTO;
import com.ecom.service.dto.VerifyOtpRequestDTO;
import java.time.Instant;
import java.util.List;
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

    private static final int OTP_LENGTH = 6;
    private static final int OTP_EXPIRY_MINUTES = 10;
    private static final int MAX_ATTEMPTS = 5;

    public void registerUser(RegisterUserRequestDTO request) {
        otpVerificationService.verifyOtp(request.getEmail(), request.getOtp(), "REGISTRATION");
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
        otpVerificationService.verifyOtp(request.getEmail(), request.getOtp(), "PASSWORD_RESET");
        // TODO: Find user and reset password
        userService.completePasswordReset(request.getPassword(), request.getEmail());
    }
}
