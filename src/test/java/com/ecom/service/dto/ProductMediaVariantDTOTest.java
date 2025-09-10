package com.ecom.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.ecom.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class ProductMediaVariantDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(ProductMediaVariantDTO.class);
        ProductMediaVariantDTO productMediaVariantDTO1 = new ProductMediaVariantDTO();
        productMediaVariantDTO1.setId(1L);
        ProductMediaVariantDTO productMediaVariantDTO2 = new ProductMediaVariantDTO();
        assertThat(productMediaVariantDTO1).isNotEqualTo(productMediaVariantDTO2);
        productMediaVariantDTO2.setId(productMediaVariantDTO1.getId());
        assertThat(productMediaVariantDTO1).isEqualTo(productMediaVariantDTO2);
        productMediaVariantDTO2.setId(2L);
        assertThat(productMediaVariantDTO1).isNotEqualTo(productMediaVariantDTO2);
        productMediaVariantDTO1.setId(null);
        assertThat(productMediaVariantDTO1).isNotEqualTo(productMediaVariantDTO2);
    }
}
