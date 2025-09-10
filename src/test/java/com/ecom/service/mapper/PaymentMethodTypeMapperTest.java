package com.ecom.service.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PaymentMethodTypeMapperTest {

    private PaymentMethodTypeMapper paymentMethodTypeMapper;

    @BeforeEach
    public void setUp() {
        paymentMethodTypeMapper = new PaymentMethodTypeMapperImpl();
    }
}
