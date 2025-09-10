package com.ecom.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.ecom.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class AuthenticationLogDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(AuthenticationLogDTO.class);
        AuthenticationLogDTO authenticationLogDTO1 = new AuthenticationLogDTO();
        authenticationLogDTO1.setId(1L);
        AuthenticationLogDTO authenticationLogDTO2 = new AuthenticationLogDTO();
        assertThat(authenticationLogDTO1).isNotEqualTo(authenticationLogDTO2);
        authenticationLogDTO2.setId(authenticationLogDTO1.getId());
        assertThat(authenticationLogDTO1).isEqualTo(authenticationLogDTO2);
        authenticationLogDTO2.setId(2L);
        assertThat(authenticationLogDTO1).isNotEqualTo(authenticationLogDTO2);
        authenticationLogDTO1.setId(null);
        assertThat(authenticationLogDTO1).isNotEqualTo(authenticationLogDTO2);
    }
}
