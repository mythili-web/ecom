package com.ecom.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.ecom.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class RegionalPaymentMethodDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(RegionalPaymentMethodDTO.class);
        RegionalPaymentMethodDTO regionalPaymentMethodDTO1 = new RegionalPaymentMethodDTO();
        regionalPaymentMethodDTO1.setId(1L);
        RegionalPaymentMethodDTO regionalPaymentMethodDTO2 = new RegionalPaymentMethodDTO();
        assertThat(regionalPaymentMethodDTO1).isNotEqualTo(regionalPaymentMethodDTO2);
        regionalPaymentMethodDTO2.setId(regionalPaymentMethodDTO1.getId());
        assertThat(regionalPaymentMethodDTO1).isEqualTo(regionalPaymentMethodDTO2);
        regionalPaymentMethodDTO2.setId(2L);
        assertThat(regionalPaymentMethodDTO1).isNotEqualTo(regionalPaymentMethodDTO2);
        regionalPaymentMethodDTO1.setId(null);
        assertThat(regionalPaymentMethodDTO1).isNotEqualTo(regionalPaymentMethodDTO2);
    }
}
