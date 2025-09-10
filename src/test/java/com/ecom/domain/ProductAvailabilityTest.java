package com.ecom.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.ecom.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class ProductAvailabilityTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(ProductAvailability.class);
        ProductAvailability productAvailability1 = new ProductAvailability();
        productAvailability1.setId(1L);
        ProductAvailability productAvailability2 = new ProductAvailability();
        productAvailability2.setId(productAvailability1.getId());
        assertThat(productAvailability1).isEqualTo(productAvailability2);
        productAvailability2.setId(2L);
        assertThat(productAvailability1).isNotEqualTo(productAvailability2);
        productAvailability1.setId(null);
        assertThat(productAvailability1).isNotEqualTo(productAvailability2);
    }
}
