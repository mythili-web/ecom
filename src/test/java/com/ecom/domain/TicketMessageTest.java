package com.ecom.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.ecom.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class TicketMessageTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(TicketMessage.class);
        TicketMessage ticketMessage1 = new TicketMessage();
        ticketMessage1.setId(1L);
        TicketMessage ticketMessage2 = new TicketMessage();
        ticketMessage2.setId(ticketMessage1.getId());
        assertThat(ticketMessage1).isEqualTo(ticketMessage2);
        ticketMessage2.setId(2L);
        assertThat(ticketMessage1).isNotEqualTo(ticketMessage2);
        ticketMessage1.setId(null);
        assertThat(ticketMessage1).isNotEqualTo(ticketMessage2);
    }
}
