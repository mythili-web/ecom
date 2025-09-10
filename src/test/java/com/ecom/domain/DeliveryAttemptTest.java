package com.ecom.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.ecom.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class DeliveryAttemptTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(DeliveryAttempt.class);
        DeliveryAttempt deliveryAttempt1 = new DeliveryAttempt();
        deliveryAttempt1.setId(1L);
        DeliveryAttempt deliveryAttempt2 = new DeliveryAttempt();
        deliveryAttempt2.setId(deliveryAttempt1.getId());
        assertThat(deliveryAttempt1).isEqualTo(deliveryAttempt2);
        deliveryAttempt2.setId(2L);
        assertThat(deliveryAttempt1).isNotEqualTo(deliveryAttempt2);
        deliveryAttempt1.setId(null);
        assertThat(deliveryAttempt1).isNotEqualTo(deliveryAttempt2);
    }
}
