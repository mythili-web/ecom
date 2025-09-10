package com.ecom.service.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class FAQMapperTest {

    private FAQMapper fAQMapper;

    @BeforeEach
    public void setUp() {
        fAQMapper = new FAQMapperImpl();
    }
}
