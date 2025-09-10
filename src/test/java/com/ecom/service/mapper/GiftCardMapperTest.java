package com.ecom.service.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class GiftCardMapperTest {

    private GiftCardMapper giftCardMapper;

    @BeforeEach
    public void setUp() {
        giftCardMapper = new GiftCardMapperImpl();
    }
}
