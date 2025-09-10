package com.ecom.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.ecom.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class SupportAgentDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(SupportAgentDTO.class);
        SupportAgentDTO supportAgentDTO1 = new SupportAgentDTO();
        supportAgentDTO1.setId(1L);
        SupportAgentDTO supportAgentDTO2 = new SupportAgentDTO();
        assertThat(supportAgentDTO1).isNotEqualTo(supportAgentDTO2);
        supportAgentDTO2.setId(supportAgentDTO1.getId());
        assertThat(supportAgentDTO1).isEqualTo(supportAgentDTO2);
        supportAgentDTO2.setId(2L);
        assertThat(supportAgentDTO1).isNotEqualTo(supportAgentDTO2);
        supportAgentDTO1.setId(null);
        assertThat(supportAgentDTO1).isNotEqualTo(supportAgentDTO2);
    }
}
