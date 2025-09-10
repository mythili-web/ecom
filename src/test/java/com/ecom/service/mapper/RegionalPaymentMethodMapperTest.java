package com.ecom.service.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class RegionalPaymentMethodMapperTest {

    private RegionalPaymentMethodMapper regionalPaymentMethodMapper;

    @BeforeEach
    public void setUp() {
        regionalPaymentMethodMapper = new RegionalPaymentMethodMapperImpl();
    }
}
