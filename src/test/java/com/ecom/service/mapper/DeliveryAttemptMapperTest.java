package com.ecom.service.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DeliveryAttemptMapperTest {

    private DeliveryAttemptMapper deliveryAttemptMapper;

    @BeforeEach
    public void setUp() {
        deliveryAttemptMapper = new DeliveryAttemptMapperImpl();
    }
}
