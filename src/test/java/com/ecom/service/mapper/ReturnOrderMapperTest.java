package com.ecom.service.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ReturnOrderMapperTest {

    private ReturnOrderMapper returnOrderMapper;

    @BeforeEach
    public void setUp() {
        returnOrderMapper = new ReturnOrderMapperImpl();
    }
}
