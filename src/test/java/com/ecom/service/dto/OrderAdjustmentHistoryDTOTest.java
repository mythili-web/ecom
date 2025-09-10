package com.ecom.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.ecom.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class OrderAdjustmentHistoryDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(OrderAdjustmentHistoryDTO.class);
        OrderAdjustmentHistoryDTO orderAdjustmentHistoryDTO1 = new OrderAdjustmentHistoryDTO();
        orderAdjustmentHistoryDTO1.setId(1L);
        OrderAdjustmentHistoryDTO orderAdjustmentHistoryDTO2 = new OrderAdjustmentHistoryDTO();
        assertThat(orderAdjustmentHistoryDTO1).isNotEqualTo(orderAdjustmentHistoryDTO2);
        orderAdjustmentHistoryDTO2.setId(orderAdjustmentHistoryDTO1.getId());
        assertThat(orderAdjustmentHistoryDTO1).isEqualTo(orderAdjustmentHistoryDTO2);
        orderAdjustmentHistoryDTO2.setId(2L);
        assertThat(orderAdjustmentHistoryDTO1).isNotEqualTo(orderAdjustmentHistoryDTO2);
        orderAdjustmentHistoryDTO1.setId(null);
        assertThat(orderAdjustmentHistoryDTO1).isNotEqualTo(orderAdjustmentHistoryDTO2);
    }
}
