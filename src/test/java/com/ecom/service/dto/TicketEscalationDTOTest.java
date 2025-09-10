package com.ecom.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.ecom.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class TicketEscalationDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(TicketEscalationDTO.class);
        TicketEscalationDTO ticketEscalationDTO1 = new TicketEscalationDTO();
        ticketEscalationDTO1.setId(1L);
        TicketEscalationDTO ticketEscalationDTO2 = new TicketEscalationDTO();
        assertThat(ticketEscalationDTO1).isNotEqualTo(ticketEscalationDTO2);
        ticketEscalationDTO2.setId(ticketEscalationDTO1.getId());
        assertThat(ticketEscalationDTO1).isEqualTo(ticketEscalationDTO2);
        ticketEscalationDTO2.setId(2L);
        assertThat(ticketEscalationDTO1).isNotEqualTo(ticketEscalationDTO2);
        ticketEscalationDTO1.setId(null);
        assertThat(ticketEscalationDTO1).isNotEqualTo(ticketEscalationDTO2);
    }
}
