package com.ecom.service.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ProductAvailabilityMapperTest {

    private ProductAvailabilityMapper productAvailabilityMapper;

    @BeforeEach
    public void setUp() {
        productAvailabilityMapper = new ProductAvailabilityMapperImpl();
    }
}
