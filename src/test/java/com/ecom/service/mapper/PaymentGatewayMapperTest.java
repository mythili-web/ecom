package com.ecom.service.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PaymentGatewayMapperTest {

    private PaymentGatewayMapper paymentGatewayMapper;

    @BeforeEach
    public void setUp() {
        paymentGatewayMapper = new PaymentGatewayMapperImpl();
    }
}
