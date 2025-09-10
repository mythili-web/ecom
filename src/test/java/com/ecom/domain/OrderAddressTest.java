package com.ecom.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.ecom.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class OrderAddressTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(OrderAddress.class);
        OrderAddress orderAddress1 = new OrderAddress();
        orderAddress1.setId(1L);
        OrderAddress orderAddress2 = new OrderAddress();
        orderAddress2.setId(orderAddress1.getId());
        assertThat(orderAddress1).isEqualTo(orderAddress2);
        orderAddress2.setId(2L);
        assertThat(orderAddress1).isNotEqualTo(orderAddress2);
        orderAddress1.setId(null);
        assertThat(orderAddress1).isNotEqualTo(orderAddress2);
    }
}
