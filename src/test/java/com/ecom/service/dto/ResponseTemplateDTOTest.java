package com.ecom.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.ecom.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class ResponseTemplateDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(ResponseTemplateDTO.class);
        ResponseTemplateDTO responseTemplateDTO1 = new ResponseTemplateDTO();
        responseTemplateDTO1.setId(1L);
        ResponseTemplateDTO responseTemplateDTO2 = new ResponseTemplateDTO();
        assertThat(responseTemplateDTO1).isNotEqualTo(responseTemplateDTO2);
        responseTemplateDTO2.setId(responseTemplateDTO1.getId());
        assertThat(responseTemplateDTO1).isEqualTo(responseTemplateDTO2);
        responseTemplateDTO2.setId(2L);
        assertThat(responseTemplateDTO1).isNotEqualTo(responseTemplateDTO2);
        responseTemplateDTO1.setId(null);
        assertThat(responseTemplateDTO1).isNotEqualTo(responseTemplateDTO2);
    }
}
