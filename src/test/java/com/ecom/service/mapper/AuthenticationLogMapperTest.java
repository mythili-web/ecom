package com.ecom.service.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AuthenticationLogMapperTest {

    private AuthenticationLogMapper authenticationLogMapper;

    @BeforeEach
    public void setUp() {
        authenticationLogMapper = new AuthenticationLogMapperImpl();
    }
}
