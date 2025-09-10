package com.ecom.service.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SearchQueryMapperTest {

    private SearchQueryMapper searchQueryMapper;

    @BeforeEach
    public void setUp() {
        searchQueryMapper = new SearchQueryMapperImpl();
    }
}
