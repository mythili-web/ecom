package com.ecom.service.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class OrderAdjustmentHistoryMapperTest {

    private OrderAdjustmentHistoryMapper orderAdjustmentHistoryMapper;

    @BeforeEach
    public void setUp() {
        orderAdjustmentHistoryMapper = new OrderAdjustmentHistoryMapperImpl();
    }
}
