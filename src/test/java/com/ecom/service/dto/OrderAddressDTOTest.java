package com.ecom.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.ecom.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class OrderAddressDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(OrderAddressDTO.class);
        OrderAddressDTO orderAddressDTO1 = new OrderAddressDTO();
        orderAddressDTO1.setId(1L);
        OrderAddressDTO orderAddressDTO2 = new OrderAddressDTO();
        assertThat(orderAddressDTO1).isNotEqualTo(orderAddressDTO2);
        orderAddressDTO2.setId(orderAddressDTO1.getId());
        assertThat(orderAddressDTO1).isEqualTo(orderAddressDTO2);
        orderAddressDTO2.setId(2L);
        assertThat(orderAddressDTO1).isNotEqualTo(orderAddressDTO2);
        orderAddressDTO1.setId(null);
        assertThat(orderAddressDTO1).isNotEqualTo(orderAddressDTO2);
    }
}
