package com.ecom.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.ecom.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class SecurityLevelDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(SecurityLevelDTO.class);
        SecurityLevelDTO securityLevelDTO1 = new SecurityLevelDTO();
        securityLevelDTO1.setId(1L);
        SecurityLevelDTO securityLevelDTO2 = new SecurityLevelDTO();
        assertThat(securityLevelDTO1).isNotEqualTo(securityLevelDTO2);
        securityLevelDTO2.setId(securityLevelDTO1.getId());
        assertThat(securityLevelDTO1).isEqualTo(securityLevelDTO2);
        securityLevelDTO2.setId(2L);
        assertThat(securityLevelDTO1).isNotEqualTo(securityLevelDTO2);
        securityLevelDTO1.setId(null);
        assertThat(securityLevelDTO1).isNotEqualTo(securityLevelDTO2);
    }
}
