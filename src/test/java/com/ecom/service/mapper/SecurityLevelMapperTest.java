package com.ecom.service.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SecurityLevelMapperTest {

    private SecurityLevelMapper securityLevelMapper;

    @BeforeEach
    public void setUp() {
        securityLevelMapper = new SecurityLevelMapperImpl();
    }
}
