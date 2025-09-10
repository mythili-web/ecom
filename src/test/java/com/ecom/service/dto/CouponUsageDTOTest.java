package com.ecom.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.ecom.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class CouponUsageDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(CouponUsageDTO.class);
        CouponUsageDTO couponUsageDTO1 = new CouponUsageDTO();
        couponUsageDTO1.setId(1L);
        CouponUsageDTO couponUsageDTO2 = new CouponUsageDTO();
        assertThat(couponUsageDTO1).isNotEqualTo(couponUsageDTO2);
        couponUsageDTO2.setId(couponUsageDTO1.getId());
        assertThat(couponUsageDTO1).isEqualTo(couponUsageDTO2);
        couponUsageDTO2.setId(2L);
        assertThat(couponUsageDTO1).isNotEqualTo(couponUsageDTO2);
        couponUsageDTO1.setId(null);
        assertThat(couponUsageDTO1).isNotEqualTo(couponUsageDTO2);
    }
}
