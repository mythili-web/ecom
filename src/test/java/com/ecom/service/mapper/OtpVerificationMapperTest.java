package com.ecom.service.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class OtpVerificationMapperTest {

    private OtpVerificationMapper otpVerificationMapper;

    @BeforeEach
    public void setUp() {
        otpVerificationMapper = new OtpVerificationMapperImpl();
    }
}
