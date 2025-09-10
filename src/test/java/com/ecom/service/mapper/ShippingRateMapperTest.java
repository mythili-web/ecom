package com.ecom.service.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ShippingRateMapperTest {

    private ShippingRateMapper shippingRateMapper;

    @BeforeEach
    public void setUp() {
        shippingRateMapper = new ShippingRateMapperImpl();
    }
}
