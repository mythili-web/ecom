package com.ecom.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.ecom.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class GiftCardTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(GiftCard.class);
        GiftCard giftCard1 = new GiftCard();
        giftCard1.setId(1L);
        GiftCard giftCard2 = new GiftCard();
        giftCard2.setId(giftCard1.getId());
        assertThat(giftCard1).isEqualTo(giftCard2);
        giftCard2.setId(2L);
        assertThat(giftCard1).isNotEqualTo(giftCard2);
        giftCard1.setId(null);
        assertThat(giftCard1).isNotEqualTo(giftCard2);
    }
}
