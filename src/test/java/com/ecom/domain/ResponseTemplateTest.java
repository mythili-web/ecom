package com.ecom.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.ecom.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class ResponseTemplateTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(ResponseTemplate.class);
        ResponseTemplate responseTemplate1 = new ResponseTemplate();
        responseTemplate1.setId(1L);
        ResponseTemplate responseTemplate2 = new ResponseTemplate();
        responseTemplate2.setId(responseTemplate1.getId());
        assertThat(responseTemplate1).isEqualTo(responseTemplate2);
        responseTemplate2.setId(2L);
        assertThat(responseTemplate1).isNotEqualTo(responseTemplate2);
        responseTemplate1.setId(null);
        assertThat(responseTemplate1).isNotEqualTo(responseTemplate2);
    }
}
