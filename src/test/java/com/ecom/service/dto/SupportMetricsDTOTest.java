package com.ecom.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.ecom.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class SupportMetricsDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(SupportMetricsDTO.class);
        SupportMetricsDTO supportMetricsDTO1 = new SupportMetricsDTO();
        supportMetricsDTO1.setId(1L);
        SupportMetricsDTO supportMetricsDTO2 = new SupportMetricsDTO();
        assertThat(supportMetricsDTO1).isNotEqualTo(supportMetricsDTO2);
        supportMetricsDTO2.setId(supportMetricsDTO1.getId());
        assertThat(supportMetricsDTO1).isEqualTo(supportMetricsDTO2);
        supportMetricsDTO2.setId(2L);
        assertThat(supportMetricsDTO1).isNotEqualTo(supportMetricsDTO2);
        supportMetricsDTO1.setId(null);
        assertThat(supportMetricsDTO1).isNotEqualTo(supportMetricsDTO2);
    }
}
