package com.ecom.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.ecom.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class WishlistItemTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(WishlistItem.class);
        WishlistItem wishlistItem1 = new WishlistItem();
        wishlistItem1.setId(1L);
        WishlistItem wishlistItem2 = new WishlistItem();
        wishlistItem2.setId(wishlistItem1.getId());
        assertThat(wishlistItem1).isEqualTo(wishlistItem2);
        wishlistItem2.setId(2L);
        assertThat(wishlistItem1).isNotEqualTo(wishlistItem2);
        wishlistItem1.setId(null);
        assertThat(wishlistItem1).isNotEqualTo(wishlistItem2);
    }
}
