package com.ecom.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.ecom.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class DeliveryAttemptDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(DeliveryAttemptDTO.class);
        DeliveryAttemptDTO deliveryAttemptDTO1 = new DeliveryAttemptDTO();
        deliveryAttemptDTO1.setId(1L);
        DeliveryAttemptDTO deliveryAttemptDTO2 = new DeliveryAttemptDTO();
        assertThat(deliveryAttemptDTO1).isNotEqualTo(deliveryAttemptDTO2);
        deliveryAttemptDTO2.setId(deliveryAttemptDTO1.getId());
        assertThat(deliveryAttemptDTO1).isEqualTo(deliveryAttemptDTO2);
        deliveryAttemptDTO2.setId(2L);
        assertThat(deliveryAttemptDTO1).isNotEqualTo(deliveryAttemptDTO2);
        deliveryAttemptDTO1.setId(null);
        assertThat(deliveryAttemptDTO1).isNotEqualTo(deliveryAttemptDTO2);
    }
}
