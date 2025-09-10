package com.ecom.service.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class OrderAddressMapperTest {

    private OrderAddressMapper orderAddressMapper;

    @BeforeEach
    public void setUp() {
        orderAddressMapper = new OrderAddressMapperImpl();
    }
}
