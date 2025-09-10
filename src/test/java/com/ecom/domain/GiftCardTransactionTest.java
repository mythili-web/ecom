package com.ecom.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.ecom.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class GiftCardTransactionTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(GiftCardTransaction.class);
        GiftCardTransaction giftCardTransaction1 = new GiftCardTransaction();
        giftCardTransaction1.setId(1L);
        GiftCardTransaction giftCardTransaction2 = new GiftCardTransaction();
        giftCardTransaction2.setId(giftCardTransaction1.getId());
        assertThat(giftCardTransaction1).isEqualTo(giftCardTransaction2);
        giftCardTransaction2.setId(2L);
        assertThat(giftCardTransaction1).isNotEqualTo(giftCardTransaction2);
        giftCardTransaction1.setId(null);
        assertThat(giftCardTransaction1).isNotEqualTo(giftCardTransaction2);
    }
}
