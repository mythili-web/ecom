package com.ecom.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.ecom.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class ProductAvailabilityDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(ProductAvailabilityDTO.class);
        ProductAvailabilityDTO productAvailabilityDTO1 = new ProductAvailabilityDTO();
        productAvailabilityDTO1.setId(1L);
        ProductAvailabilityDTO productAvailabilityDTO2 = new ProductAvailabilityDTO();
        assertThat(productAvailabilityDTO1).isNotEqualTo(productAvailabilityDTO2);
        productAvailabilityDTO2.setId(productAvailabilityDTO1.getId());
        assertThat(productAvailabilityDTO1).isEqualTo(productAvailabilityDTO2);
        productAvailabilityDTO2.setId(2L);
        assertThat(productAvailabilityDTO1).isNotEqualTo(productAvailabilityDTO2);
        productAvailabilityDTO1.setId(null);
        assertThat(productAvailabilityDTO1).isNotEqualTo(productAvailabilityDTO2);
    }
}
