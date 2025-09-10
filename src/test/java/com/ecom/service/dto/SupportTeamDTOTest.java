package com.ecom.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.ecom.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class SupportTeamDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(SupportTeamDTO.class);
        SupportTeamDTO supportTeamDTO1 = new SupportTeamDTO();
        supportTeamDTO1.setId(1L);
        SupportTeamDTO supportTeamDTO2 = new SupportTeamDTO();
        assertThat(supportTeamDTO1).isNotEqualTo(supportTeamDTO2);
        supportTeamDTO2.setId(supportTeamDTO1.getId());
        assertThat(supportTeamDTO1).isEqualTo(supportTeamDTO2);
        supportTeamDTO2.setId(2L);
        assertThat(supportTeamDTO1).isNotEqualTo(supportTeamDTO2);
        supportTeamDTO1.setId(null);
        assertThat(supportTeamDTO1).isNotEqualTo(supportTeamDTO2);
    }
}
