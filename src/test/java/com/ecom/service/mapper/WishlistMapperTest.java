package com.ecom.service.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class WishlistMapperTest {

    private WishlistMapper wishlistMapper;

    @BeforeEach
    public void setUp() {
        wishlistMapper = new WishlistMapperImpl();
    }
}
