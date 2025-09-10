package com.ecom.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.ecom.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class OtpVerificationTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(OtpVerification.class);
        OtpVerification otpVerification1 = new OtpVerification();
        otpVerification1.setId(1L);
        OtpVerification otpVerification2 = new OtpVerification();
        otpVerification2.setId(otpVerification1.getId());
        assertThat(otpVerification1).isEqualTo(otpVerification2);
        otpVerification2.setId(2L);
        assertThat(otpVerification1).isNotEqualTo(otpVerification2);
        otpVerification1.setId(null);
        assertThat(otpVerification1).isNotEqualTo(otpVerification2);
    }
}
