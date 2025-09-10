package com.ecom.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.ecom.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class CouponUsageTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(CouponUsage.class);
        CouponUsage couponUsage1 = new CouponUsage();
        couponUsage1.setId(1L);
        CouponUsage couponUsage2 = new CouponUsage();
        couponUsage2.setId(couponUsage1.getId());
        assertThat(couponUsage1).isEqualTo(couponUsage2);
        couponUsage2.setId(2L);
        assertThat(couponUsage1).isNotEqualTo(couponUsage2);
        couponUsage1.setId(null);
        assertThat(couponUsage1).isNotEqualTo(couponUsage2);
    }
}
