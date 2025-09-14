package com.ecom.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.ecom.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class CartItemTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(CartItem.class);
        CartItem cartItem1 = new CartItem();
        cartItem1.setId(1L);
        cartItem1.setItemSeqId(100);
        CartItem cartItem2 = new CartItem();
        cartItem2.setId(cartItem1.getId());
        cartItem2.setItemSeqId(cartItem1.getItemSeqId());
        assertThat(cartItem1).isEqualTo(cartItem2);
        cartItem2.setId(2L);
        cartItem2.setItemSeqId(101);
        assertThat(cartItem1).isNotEqualTo(cartItem2);
        cartItem1.setId(null);
        assertThat(cartItem1).isNotEqualTo(cartItem2);
    }
}
