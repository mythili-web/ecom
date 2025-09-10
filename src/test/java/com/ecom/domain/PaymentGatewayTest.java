package com.ecom.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.ecom.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class PaymentGatewayTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(PaymentGateway.class);
        PaymentGateway paymentGateway1 = new PaymentGateway();
        paymentGateway1.setId(1L);
        PaymentGateway paymentGateway2 = new PaymentGateway();
        paymentGateway2.setId(paymentGateway1.getId());
        assertThat(paymentGateway1).isEqualTo(paymentGateway2);
        paymentGateway2.setId(2L);
        assertThat(paymentGateway1).isNotEqualTo(paymentGateway2);
        paymentGateway1.setId(null);
        assertThat(paymentGateway1).isNotEqualTo(paymentGateway2);
    }
}
