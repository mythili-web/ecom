package com.ecom.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.ecom.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class SupportAgentTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(SupportAgent.class);
        SupportAgent supportAgent1 = new SupportAgent();
        supportAgent1.setId(1L);
        SupportAgent supportAgent2 = new SupportAgent();
        supportAgent2.setId(supportAgent1.getId());
        assertThat(supportAgent1).isEqualTo(supportAgent2);
        supportAgent2.setId(2L);
        assertThat(supportAgent1).isNotEqualTo(supportAgent2);
        supportAgent1.setId(null);
        assertThat(supportAgent1).isNotEqualTo(supportAgent2);
    }
}
