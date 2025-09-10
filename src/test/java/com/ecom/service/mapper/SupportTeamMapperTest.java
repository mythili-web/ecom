package com.ecom.service.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SupportTeamMapperTest {

    private SupportTeamMapper supportTeamMapper;

    @BeforeEach
    public void setUp() {
        supportTeamMapper = new SupportTeamMapperImpl();
    }
}
