package com.ecom.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.ecom.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class ContactFormTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(ContactForm.class);
        ContactForm contactForm1 = new ContactForm();
        contactForm1.setId(1L);
        ContactForm contactForm2 = new ContactForm();
        contactForm2.setId(contactForm1.getId());
        assertThat(contactForm1).isEqualTo(contactForm2);
        contactForm2.setId(2L);
        assertThat(contactForm1).isNotEqualTo(contactForm2);
        contactForm1.setId(null);
        assertThat(contactForm1).isNotEqualTo(contactForm2);
    }
}
