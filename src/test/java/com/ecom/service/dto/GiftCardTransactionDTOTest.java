package com.ecom.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.ecom.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class GiftCardTransactionDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(GiftCardTransactionDTO.class);
        GiftCardTransactionDTO giftCardTransactionDTO1 = new GiftCardTransactionDTO();
        giftCardTransactionDTO1.setId(1L);
        GiftCardTransactionDTO giftCardTransactionDTO2 = new GiftCardTransactionDTO();
        assertThat(giftCardTransactionDTO1).isNotEqualTo(giftCardTransactionDTO2);
        giftCardTransactionDTO2.setId(giftCardTransactionDTO1.getId());
        assertThat(giftCardTransactionDTO1).isEqualTo(giftCardTransactionDTO2);
        giftCardTransactionDTO2.setId(2L);
        assertThat(giftCardTransactionDTO1).isNotEqualTo(giftCardTransactionDTO2);
        giftCardTransactionDTO1.setId(null);
        assertThat(giftCardTransactionDTO1).isNotEqualTo(giftCardTransactionDTO2);
    }
}
