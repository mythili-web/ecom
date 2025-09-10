package com.ecom.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.ecom.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class ShippingRateDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(ShippingRateDTO.class);
        ShippingRateDTO shippingRateDTO1 = new ShippingRateDTO();
        shippingRateDTO1.setId(1L);
        ShippingRateDTO shippingRateDTO2 = new ShippingRateDTO();
        assertThat(shippingRateDTO1).isNotEqualTo(shippingRateDTO2);
        shippingRateDTO2.setId(shippingRateDTO1.getId());
        assertThat(shippingRateDTO1).isEqualTo(shippingRateDTO2);
        shippingRateDTO2.setId(2L);
        assertThat(shippingRateDTO1).isNotEqualTo(shippingRateDTO2);
        shippingRateDTO1.setId(null);
        assertThat(shippingRateDTO1).isNotEqualTo(shippingRateDTO2);
    }
}
