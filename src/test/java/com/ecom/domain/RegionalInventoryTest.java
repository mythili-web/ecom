package com.ecom.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.ecom.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class RegionalInventoryTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(RegionalInventory.class);
        RegionalInventory regionalInventory1 = new RegionalInventory();
        regionalInventory1.setId(1L);
        RegionalInventory regionalInventory2 = new RegionalInventory();
        regionalInventory2.setId(regionalInventory1.getId());
        assertThat(regionalInventory1).isEqualTo(regionalInventory2);
        regionalInventory2.setId(2L);
        assertThat(regionalInventory1).isNotEqualTo(regionalInventory2);
        regionalInventory1.setId(null);
        assertThat(regionalInventory1).isNotEqualTo(regionalInventory2);
    }
}
