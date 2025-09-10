package com.ecom.service.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ReviewResponseMapperTest {

    private ReviewResponseMapper reviewResponseMapper;

    @BeforeEach
    public void setUp() {
        reviewResponseMapper = new ReviewResponseMapperImpl();
    }
}
