package com.ecom.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.ecom.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class PaymentMethodTypeDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(PaymentMethodTypeDTO.class);
        PaymentMethodTypeDTO paymentMethodTypeDTO1 = new PaymentMethodTypeDTO();
        paymentMethodTypeDTO1.setId(1L);
        PaymentMethodTypeDTO paymentMethodTypeDTO2 = new PaymentMethodTypeDTO();
        assertThat(paymentMethodTypeDTO1).isNotEqualTo(paymentMethodTypeDTO2);
        paymentMethodTypeDTO2.setId(paymentMethodTypeDTO1.getId());
        assertThat(paymentMethodTypeDTO1).isEqualTo(paymentMethodTypeDTO2);
        paymentMethodTypeDTO2.setId(2L);
        assertThat(paymentMethodTypeDTO1).isNotEqualTo(paymentMethodTypeDTO2);
        paymentMethodTypeDTO1.setId(null);
        assertThat(paymentMethodTypeDTO1).isNotEqualTo(paymentMethodTypeDTO2);
    }
}
