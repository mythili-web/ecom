package com.ecom.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.ecom.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class GiftCardDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(GiftCardDTO.class);
        GiftCardDTO giftCardDTO1 = new GiftCardDTO();
        giftCardDTO1.setId(1L);
        GiftCardDTO giftCardDTO2 = new GiftCardDTO();
        assertThat(giftCardDTO1).isNotEqualTo(giftCardDTO2);
        giftCardDTO2.setId(giftCardDTO1.getId());
        assertThat(giftCardDTO1).isEqualTo(giftCardDTO2);
        giftCardDTO2.setId(2L);
        assertThat(giftCardDTO1).isNotEqualTo(giftCardDTO2);
        giftCardDTO1.setId(null);
        assertThat(giftCardDTO1).isNotEqualTo(giftCardDTO2);
    }
}
