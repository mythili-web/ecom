package com.ecom.service.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SupportAgentMapperTest {

    private SupportAgentMapper supportAgentMapper;

    @BeforeEach
    public void setUp() {
        supportAgentMapper = new SupportAgentMapperImpl();
    }
}
