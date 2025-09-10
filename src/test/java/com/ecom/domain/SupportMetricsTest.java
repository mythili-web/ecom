package com.ecom.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.ecom.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class SupportMetricsTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(SupportMetrics.class);
        SupportMetrics supportMetrics1 = new SupportMetrics();
        supportMetrics1.setId(1L);
        SupportMetrics supportMetrics2 = new SupportMetrics();
        supportMetrics2.setId(supportMetrics1.getId());
        assertThat(supportMetrics1).isEqualTo(supportMetrics2);
        supportMetrics2.setId(2L);
        assertThat(supportMetrics1).isNotEqualTo(supportMetrics2);
        supportMetrics1.setId(null);
        assertThat(supportMetrics1).isNotEqualTo(supportMetrics2);
    }
}
