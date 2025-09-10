package com.ecom.service.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ResponseTemplateMapperTest {

    private ResponseTemplateMapper responseTemplateMapper;

    @BeforeEach
    public void setUp() {
        responseTemplateMapper = new ResponseTemplateMapperImpl();
    }
}
