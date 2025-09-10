package com.ecom.service.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SupportTicketMapperTest {

    private SupportTicketMapper supportTicketMapper;

    @BeforeEach
    public void setUp() {
        supportTicketMapper = new SupportTicketMapperImpl();
    }
}
