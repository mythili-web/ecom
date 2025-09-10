package com.ecom.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.ecom.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class ProductMediaDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(ProductMediaDTO.class);
        ProductMediaDTO productMediaDTO1 = new ProductMediaDTO();
        productMediaDTO1.setId(1L);
        ProductMediaDTO productMediaDTO2 = new ProductMediaDTO();
        assertThat(productMediaDTO1).isNotEqualTo(productMediaDTO2);
        productMediaDTO2.setId(productMediaDTO1.getId());
        assertThat(productMediaDTO1).isEqualTo(productMediaDTO2);
        productMediaDTO2.setId(2L);
        assertThat(productMediaDTO1).isNotEqualTo(productMediaDTO2);
        productMediaDTO1.setId(null);
        assertThat(productMediaDTO1).isNotEqualTo(productMediaDTO2);
    }
}
