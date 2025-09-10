package com.ecom.service.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ReturnOrderItemMapperTest {

    private ReturnOrderItemMapper returnOrderItemMapper;

    @BeforeEach
    public void setUp() {
        returnOrderItemMapper = new ReturnOrderItemMapperImpl();
    }
}
