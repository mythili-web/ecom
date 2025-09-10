package com.ecom.service.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TicketMessageMapperTest {

    private TicketMessageMapper ticketMessageMapper;

    @BeforeEach
    public void setUp() {
        ticketMessageMapper = new TicketMessageMapperImpl();
    }
}
