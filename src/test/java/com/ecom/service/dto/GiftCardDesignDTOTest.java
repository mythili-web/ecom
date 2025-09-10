package com.ecom.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.ecom.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class GiftCardDesignDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(GiftCardDesignDTO.class);
        GiftCardDesignDTO giftCardDesignDTO1 = new GiftCardDesignDTO();
        giftCardDesignDTO1.setId(1L);
        GiftCardDesignDTO giftCardDesignDTO2 = new GiftCardDesignDTO();
        assertThat(giftCardDesignDTO1).isNotEqualTo(giftCardDesignDTO2);
        giftCardDesignDTO2.setId(giftCardDesignDTO1.getId());
        assertThat(giftCardDesignDTO1).isEqualTo(giftCardDesignDTO2);
        giftCardDesignDTO2.setId(2L);
        assertThat(giftCardDesignDTO1).isNotEqualTo(giftCardDesignDTO2);
        giftCardDesignDTO1.setId(null);
        assertThat(giftCardDesignDTO1).isNotEqualTo(giftCardDesignDTO2);
    }
}
