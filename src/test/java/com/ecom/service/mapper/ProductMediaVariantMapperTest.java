package com.ecom.service.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ProductMediaVariantMapperTest {

    private ProductMediaVariantMapper productMediaVariantMapper;

    @BeforeEach
    public void setUp() {
        productMediaVariantMapper = new ProductMediaVariantMapperImpl();
    }
}
