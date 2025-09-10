package com.ecom.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.ecom.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class SupportTeamTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(SupportTeam.class);
        SupportTeam supportTeam1 = new SupportTeam();
        supportTeam1.setId(1L);
        SupportTeam supportTeam2 = new SupportTeam();
        supportTeam2.setId(supportTeam1.getId());
        assertThat(supportTeam1).isEqualTo(supportTeam2);
        supportTeam2.setId(2L);
        assertThat(supportTeam1).isNotEqualTo(supportTeam2);
        supportTeam1.setId(null);
        assertThat(supportTeam1).isNotEqualTo(supportTeam2);
    }
}
