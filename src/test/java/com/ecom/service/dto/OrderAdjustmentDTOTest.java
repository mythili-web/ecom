package com.ecom.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.ecom.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class OrderAdjustmentDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(OrderAdjustmentDTO.class);
        OrderAdjustmentDTO orderAdjustmentDTO1 = new OrderAdjustmentDTO();
        orderAdjustmentDTO1.setId(1L);
        OrderAdjustmentDTO orderAdjustmentDTO2 = new OrderAdjustmentDTO();
        assertThat(orderAdjustmentDTO1).isNotEqualTo(orderAdjustmentDTO2);
        orderAdjustmentDTO2.setId(orderAdjustmentDTO1.getId());
        assertThat(orderAdjustmentDTO1).isEqualTo(orderAdjustmentDTO2);
        orderAdjustmentDTO2.setId(2L);
        assertThat(orderAdjustmentDTO1).isNotEqualTo(orderAdjustmentDTO2);
        orderAdjustmentDTO1.setId(null);
        assertThat(orderAdjustmentDTO1).isNotEqualTo(orderAdjustmentDTO2);
    }
}
