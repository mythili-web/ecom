package com.ecom.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.ecom.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class AuthenticationLogTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(AuthenticationLog.class);
        AuthenticationLog authenticationLog1 = new AuthenticationLog();
        authenticationLog1.setId(1L);
        AuthenticationLog authenticationLog2 = new AuthenticationLog();
        authenticationLog2.setId(authenticationLog1.getId());
        assertThat(authenticationLog1).isEqualTo(authenticationLog2);
        authenticationLog2.setId(2L);
        assertThat(authenticationLog1).isNotEqualTo(authenticationLog2);
        authenticationLog1.setId(null);
        assertThat(authenticationLog1).isNotEqualTo(authenticationLog2);
    }
}
