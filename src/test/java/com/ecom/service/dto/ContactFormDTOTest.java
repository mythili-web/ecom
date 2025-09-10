package com.ecom.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.ecom.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class ContactFormDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(ContactFormDTO.class);
        ContactFormDTO contactFormDTO1 = new ContactFormDTO();
        contactFormDTO1.setId(1L);
        ContactFormDTO contactFormDTO2 = new ContactFormDTO();
        assertThat(contactFormDTO1).isNotEqualTo(contactFormDTO2);
        contactFormDTO2.setId(contactFormDTO1.getId());
        assertThat(contactFormDTO1).isEqualTo(contactFormDTO2);
        contactFormDTO2.setId(2L);
        assertThat(contactFormDTO1).isNotEqualTo(contactFormDTO2);
        contactFormDTO1.setId(null);
        assertThat(contactFormDTO1).isNotEqualTo(contactFormDTO2);
    }
}
