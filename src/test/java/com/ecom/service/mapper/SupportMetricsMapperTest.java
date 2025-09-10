package com.ecom.service.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SupportMetricsMapperTest {

    private SupportMetricsMapper supportMetricsMapper;

    @BeforeEach
    public void setUp() {
        supportMetricsMapper = new SupportMetricsMapperImpl();
    }
}
