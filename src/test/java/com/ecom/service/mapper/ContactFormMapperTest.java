package com.ecom.service.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ContactFormMapperTest {

    private ContactFormMapper contactFormMapper;

    @BeforeEach
    public void setUp() {
        contactFormMapper = new ContactFormMapperImpl();
    }
}
