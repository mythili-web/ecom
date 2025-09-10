package com.ecom.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.ecom.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class OrderAdjustmentHistoryTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(OrderAdjustmentHistory.class);
        OrderAdjustmentHistory orderAdjustmentHistory1 = new OrderAdjustmentHistory();
        orderAdjustmentHistory1.setId(1L);
        OrderAdjustmentHistory orderAdjustmentHistory2 = new OrderAdjustmentHistory();
        orderAdjustmentHistory2.setId(orderAdjustmentHistory1.getId());
        assertThat(orderAdjustmentHistory1).isEqualTo(orderAdjustmentHistory2);
        orderAdjustmentHistory2.setId(2L);
        assertThat(orderAdjustmentHistory1).isNotEqualTo(orderAdjustmentHistory2);
        orderAdjustmentHistory1.setId(null);
        assertThat(orderAdjustmentHistory1).isNotEqualTo(orderAdjustmentHistory2);
    }
}
