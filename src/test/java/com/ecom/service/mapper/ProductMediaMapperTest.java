package com.ecom.service.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ProductMediaMapperTest {

    private ProductMediaMapper productMediaMapper;

    @BeforeEach
    public void setUp() {
        productMediaMapper = new ProductMediaMapperImpl();
    }
}
