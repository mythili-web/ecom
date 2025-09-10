package com.ecom.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.ecom.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class GiftCardDesignTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(GiftCardDesign.class);
        GiftCardDesign giftCardDesign1 = new GiftCardDesign();
        giftCardDesign1.setId(1L);
        GiftCardDesign giftCardDesign2 = new GiftCardDesign();
        giftCardDesign2.setId(giftCardDesign1.getId());
        assertThat(giftCardDesign1).isEqualTo(giftCardDesign2);
        giftCardDesign2.setId(2L);
        assertThat(giftCardDesign1).isNotEqualTo(giftCardDesign2);
        giftCardDesign1.setId(null);
        assertThat(giftCardDesign1).isNotEqualTo(giftCardDesign2);
    }
}
