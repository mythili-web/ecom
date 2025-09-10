package com.ecom.service.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TicketEscalationMapperTest {

    private TicketEscalationMapper ticketEscalationMapper;

    @BeforeEach
    public void setUp() {
        ticketEscalationMapper = new TicketEscalationMapperImpl();
    }
}
