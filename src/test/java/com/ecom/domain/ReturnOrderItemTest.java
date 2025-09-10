package com.ecom.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.ecom.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class ReturnOrderItemTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(ReturnOrderItem.class);
        ReturnOrderItem returnOrderItem1 = new ReturnOrderItem();
        returnOrderItem1.setId(1L);
        ReturnOrderItem returnOrderItem2 = new ReturnOrderItem();
        returnOrderItem2.setId(returnOrderItem1.getId());
        assertThat(returnOrderItem1).isEqualTo(returnOrderItem2);
        returnOrderItem2.setId(2L);
        assertThat(returnOrderItem1).isNotEqualTo(returnOrderItem2);
        returnOrderItem1.setId(null);
        assertThat(returnOrderItem1).isNotEqualTo(returnOrderItem2);
    }
}
