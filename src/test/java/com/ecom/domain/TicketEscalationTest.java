package com.ecom.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.ecom.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class TicketEscalationTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(TicketEscalation.class);
        TicketEscalation ticketEscalation1 = new TicketEscalation();
        ticketEscalation1.setId(1L);
        TicketEscalation ticketEscalation2 = new TicketEscalation();
        ticketEscalation2.setId(ticketEscalation1.getId());
        assertThat(ticketEscalation1).isEqualTo(ticketEscalation2);
        ticketEscalation2.setId(2L);
        assertThat(ticketEscalation1).isNotEqualTo(ticketEscalation2);
        ticketEscalation1.setId(null);
        assertThat(ticketEscalation1).isNotEqualTo(ticketEscalation2);
    }
}
