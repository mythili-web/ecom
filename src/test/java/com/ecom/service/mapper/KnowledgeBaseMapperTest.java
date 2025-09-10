package com.ecom.service.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class KnowledgeBaseMapperTest {

    private KnowledgeBaseMapper knowledgeBaseMapper;

    @BeforeEach
    public void setUp() {
        knowledgeBaseMapper = new KnowledgeBaseMapperImpl();
    }
}
