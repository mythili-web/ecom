package com.ecom.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.ecom.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class ProductMediaTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(ProductMedia.class);
        ProductMedia productMedia1 = new ProductMedia();
        productMedia1.setId(1L);
        ProductMedia productMedia2 = new ProductMedia();
        productMedia2.setId(productMedia1.getId());
        assertThat(productMedia1).isEqualTo(productMedia2);
        productMedia2.setId(2L);
        assertThat(productMedia1).isNotEqualTo(productMedia2);
        productMedia1.setId(null);
        assertThat(productMedia1).isNotEqualTo(productMedia2);
    }
}
