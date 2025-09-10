package com.ecom.service.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class WishlistItemMapperTest {

    private WishlistItemMapper wishlistItemMapper;

    @BeforeEach
    public void setUp() {
        wishlistItemMapper = new WishlistItemMapperImpl();
    }
}
