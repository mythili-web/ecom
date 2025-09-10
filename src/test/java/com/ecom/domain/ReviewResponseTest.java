package com.ecom.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.ecom.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class ReviewResponseTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(ReviewResponse.class);
        ReviewResponse reviewResponse1 = new ReviewResponse();
        reviewResponse1.setId(1L);
        ReviewResponse reviewResponse2 = new ReviewResponse();
        reviewResponse2.setId(reviewResponse1.getId());
        assertThat(reviewResponse1).isEqualTo(reviewResponse2);
        reviewResponse2.setId(2L);
        assertThat(reviewResponse1).isNotEqualTo(reviewResponse2);
        reviewResponse1.setId(null);
        assertThat(reviewResponse1).isNotEqualTo(reviewResponse2);
    }
}
