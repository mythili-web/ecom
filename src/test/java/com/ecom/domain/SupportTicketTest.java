package com.ecom.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.ecom.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class SupportTicketTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(SupportTicket.class);
        SupportTicket supportTicket1 = new SupportTicket();
        supportTicket1.setId(1L);
        SupportTicket supportTicket2 = new SupportTicket();
        supportTicket2.setId(supportTicket1.getId());
        assertThat(supportTicket1).isEqualTo(supportTicket2);
        supportTicket2.setId(2L);
        assertThat(supportTicket1).isNotEqualTo(supportTicket2);
        supportTicket1.setId(null);
        assertThat(supportTicket1).isNotEqualTo(supportTicket2);
    }
}
