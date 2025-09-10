package com.ecom.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.ecom.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class RegionalPaymentMethodTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(RegionalPaymentMethod.class);
        RegionalPaymentMethod regionalPaymentMethod1 = new RegionalPaymentMethod();
        regionalPaymentMethod1.setId(1L);
        RegionalPaymentMethod regionalPaymentMethod2 = new RegionalPaymentMethod();
        regionalPaymentMethod2.setId(regionalPaymentMethod1.getId());
        assertThat(regionalPaymentMethod1).isEqualTo(regionalPaymentMethod2);
        regionalPaymentMethod2.setId(2L);
        assertThat(regionalPaymentMethod1).isNotEqualTo(regionalPaymentMethod2);
        regionalPaymentMethod1.setId(null);
        assertThat(regionalPaymentMethod1).isNotEqualTo(regionalPaymentMethod2);
    }
}
