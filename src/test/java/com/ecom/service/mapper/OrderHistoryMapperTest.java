package com.ecom.service.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class OrderHistoryMapperTest {

    private OrderHistoryMapper orderHistoryMapper;

    @BeforeEach
    public void setUp() {
        orderHistoryMapper = new OrderHistoryMapperImpl();
    }
}
