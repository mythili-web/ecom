package com.ecom.service.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CouponUsageMapperTest {

    private CouponUsageMapper couponUsageMapper;

    @BeforeEach
    public void setUp() {
        couponUsageMapper = new CouponUsageMapperImpl();
    }
}
