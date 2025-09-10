package com.ecom.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.ecom.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class ReviewResponseDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(ReviewResponseDTO.class);
        ReviewResponseDTO reviewResponseDTO1 = new ReviewResponseDTO();
        reviewResponseDTO1.setId(1L);
        ReviewResponseDTO reviewResponseDTO2 = new ReviewResponseDTO();
        assertThat(reviewResponseDTO1).isNotEqualTo(reviewResponseDTO2);
        reviewResponseDTO2.setId(reviewResponseDTO1.getId());
        assertThat(reviewResponseDTO1).isEqualTo(reviewResponseDTO2);
        reviewResponseDTO2.setId(2L);
        assertThat(reviewResponseDTO1).isNotEqualTo(reviewResponseDTO2);
        reviewResponseDTO1.setId(null);
        assertThat(reviewResponseDTO1).isNotEqualTo(reviewResponseDTO2);
    }
}
