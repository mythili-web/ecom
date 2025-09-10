package com.ecom.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.ecom.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class SecurityLevelTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(SecurityLevel.class);
        SecurityLevel securityLevel1 = new SecurityLevel();
        securityLevel1.setId(1L);
        SecurityLevel securityLevel2 = new SecurityLevel();
        securityLevel2.setId(securityLevel1.getId());
        assertThat(securityLevel1).isEqualTo(securityLevel2);
        securityLevel2.setId(2L);
        assertThat(securityLevel1).isNotEqualTo(securityLevel2);
        securityLevel1.setId(null);
        assertThat(securityLevel1).isNotEqualTo(securityLevel2);
    }
}
