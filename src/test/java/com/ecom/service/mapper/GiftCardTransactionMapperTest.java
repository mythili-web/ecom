package com.ecom.service.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class GiftCardTransactionMapperTest {

    private GiftCardTransactionMapper giftCardTransactionMapper;

    @BeforeEach
    public void setUp() {
        giftCardTransactionMapper = new GiftCardTransactionMapperImpl();
    }
}
