package com.ecom.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.ecom.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class SearchQueryTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(SearchQuery.class);
        SearchQuery searchQuery1 = new SearchQuery();
        searchQuery1.setId(1L);
        SearchQuery searchQuery2 = new SearchQuery();
        searchQuery2.setId(searchQuery1.getId());
        assertThat(searchQuery1).isEqualTo(searchQuery2);
        searchQuery2.setId(2L);
        assertThat(searchQuery1).isNotEqualTo(searchQuery2);
        searchQuery1.setId(null);
        assertThat(searchQuery1).isNotEqualTo(searchQuery2);
    }
}
