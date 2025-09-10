package com.ecom.service.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class OrderAdjustmentMapperTest {

    private OrderAdjustmentMapper orderAdjustmentMapper;

    @BeforeEach
    public void setUp() {
        orderAdjustmentMapper = new OrderAdjustmentMapperImpl();
    }
}
