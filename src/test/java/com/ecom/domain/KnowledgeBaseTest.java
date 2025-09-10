package com.ecom.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.ecom.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class KnowledgeBaseTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(KnowledgeBase.class);
        KnowledgeBase knowledgeBase1 = new KnowledgeBase();
        knowledgeBase1.setId(1L);
        KnowledgeBase knowledgeBase2 = new KnowledgeBase();
        knowledgeBase2.setId(knowledgeBase1.getId());
        assertThat(knowledgeBase1).isEqualTo(knowledgeBase2);
        knowledgeBase2.setId(2L);
        assertThat(knowledgeBase1).isNotEqualTo(knowledgeBase2);
        knowledgeBase1.setId(null);
        assertThat(knowledgeBase1).isNotEqualTo(knowledgeBase2);
    }
}
