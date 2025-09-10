package com.ecom.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.ecom.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class ProductMediaVariantTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(ProductMediaVariant.class);
        ProductMediaVariant productMediaVariant1 = new ProductMediaVariant();
        productMediaVariant1.setId(1L);
        ProductMediaVariant productMediaVariant2 = new ProductMediaVariant();
        productMediaVariant2.setId(productMediaVariant1.getId());
        assertThat(productMediaVariant1).isEqualTo(productMediaVariant2);
        productMediaVariant2.setId(2L);
        assertThat(productMediaVariant1).isNotEqualTo(productMediaVariant2);
        productMediaVariant1.setId(null);
        assertThat(productMediaVariant1).isNotEqualTo(productMediaVariant2);
    }
}
