package com.ecom.service.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class RegionalInventoryMapperTest {

    private RegionalInventoryMapper regionalInventoryMapper;

    @BeforeEach
    public void setUp() {
        regionalInventoryMapper = new RegionalInventoryMapperImpl();
    }
}
