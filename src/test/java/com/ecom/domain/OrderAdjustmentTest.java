package com.ecom.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.ecom.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class OrderAdjustmentTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(OrderAdjustment.class);
        OrderAdjustment orderAdjustment1 = new OrderAdjustment();
        orderAdjustment1.setId(1L);
        OrderAdjustment orderAdjustment2 = new OrderAdjustment();
        orderAdjustment2.setId(orderAdjustment1.getId());
        assertThat(orderAdjustment1).isEqualTo(orderAdjustment2);
        orderAdjustment2.setId(2L);
        assertThat(orderAdjustment1).isNotEqualTo(orderAdjustment2);
        orderAdjustment1.setId(null);
        assertThat(orderAdjustment1).isNotEqualTo(orderAdjustment2);
    }
}
