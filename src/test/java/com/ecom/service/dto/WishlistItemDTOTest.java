package com.ecom.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.ecom.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class WishlistItemDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(WishlistItemDTO.class);
        WishlistItemDTO wishlistItemDTO1 = new WishlistItemDTO();
        wishlistItemDTO1.setId(1L);
        WishlistItemDTO wishlistItemDTO2 = new WishlistItemDTO();
        assertThat(wishlistItemDTO1).isNotEqualTo(wishlistItemDTO2);
        wishlistItemDTO2.setId(wishlistItemDTO1.getId());
        assertThat(wishlistItemDTO1).isEqualTo(wishlistItemDTO2);
        wishlistItemDTO2.setId(2L);
        assertThat(wishlistItemDTO1).isNotEqualTo(wishlistItemDTO2);
        wishlistItemDTO1.setId(null);
        assertThat(wishlistItemDTO1).isNotEqualTo(wishlistItemDTO2);
    }
}
