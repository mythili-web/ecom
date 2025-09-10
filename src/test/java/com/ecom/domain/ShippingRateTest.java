package com.ecom.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.ecom.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class ShippingRateTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(ShippingRate.class);
        ShippingRate shippingRate1 = new ShippingRate();
        shippingRate1.setId(1L);
        ShippingRate shippingRate2 = new ShippingRate();
        shippingRate2.setId(shippingRate1.getId());
        assertThat(shippingRate1).isEqualTo(shippingRate2);
        shippingRate2.setId(2L);
        assertThat(shippingRate1).isNotEqualTo(shippingRate2);
        shippingRate1.setId(null);
        assertThat(shippingRate1).isNotEqualTo(shippingRate2);
    }
}
