package com.ecom.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.ecom.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class RegionalInventoryDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(RegionalInventoryDTO.class);
        RegionalInventoryDTO regionalInventoryDTO1 = new RegionalInventoryDTO();
        regionalInventoryDTO1.setId(1L);
        RegionalInventoryDTO regionalInventoryDTO2 = new RegionalInventoryDTO();
        assertThat(regionalInventoryDTO1).isNotEqualTo(regionalInventoryDTO2);
        regionalInventoryDTO2.setId(regionalInventoryDTO1.getId());
        assertThat(regionalInventoryDTO1).isEqualTo(regionalInventoryDTO2);
        regionalInventoryDTO2.setId(2L);
        assertThat(regionalInventoryDTO1).isNotEqualTo(regionalInventoryDTO2);
        regionalInventoryDTO1.setId(null);
        assertThat(regionalInventoryDTO1).isNotEqualTo(regionalInventoryDTO2);
    }
}
