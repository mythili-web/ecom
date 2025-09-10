package com.ecom.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.ecom.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class VendorAddressDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(VendorAddressDTO.class);
        VendorAddressDTO vendorAddressDTO1 = new VendorAddressDTO();
        vendorAddressDTO1.setId(1L);
        VendorAddressDTO vendorAddressDTO2 = new VendorAddressDTO();
        assertThat(vendorAddressDTO1).isNotEqualTo(vendorAddressDTO2);
        vendorAddressDTO2.setId(vendorAddressDTO1.getId());
        assertThat(vendorAddressDTO1).isEqualTo(vendorAddressDTO2);
        vendorAddressDTO2.setId(2L);
        assertThat(vendorAddressDTO1).isNotEqualTo(vendorAddressDTO2);
        vendorAddressDTO1.setId(null);
        assertThat(vendorAddressDTO1).isNotEqualTo(vendorAddressDTO2);
    }
}
