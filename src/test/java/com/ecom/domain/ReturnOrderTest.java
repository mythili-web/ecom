package com.ecom.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.ecom.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class ReturnOrderTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(ReturnOrder.class);
        ReturnOrder returnOrder1 = new ReturnOrder();
        returnOrder1.setId(1L);
        ReturnOrder returnOrder2 = new ReturnOrder();
        returnOrder2.setId(returnOrder1.getId());
        assertThat(returnOrder1).isEqualTo(returnOrder2);
        returnOrder2.setId(2L);
        assertThat(returnOrder1).isNotEqualTo(returnOrder2);
        returnOrder1.setId(null);
        assertThat(returnOrder1).isNotEqualTo(returnOrder2);
    }
}
