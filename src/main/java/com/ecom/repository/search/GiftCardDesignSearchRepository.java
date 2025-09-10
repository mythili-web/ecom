package com.ecom.repository.search;

import static org.elasticsearch.index.query.QueryBuilders.queryStringQuery;

import com.ecom.domain.GiftCardDesign;
import com.ecom.repository.GiftCardDesignRepository;
import java.util.List;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.elasticsearch.search.sort.SortBuilder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.core.ElasticsearchRestTemplate;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.query.NativeSearchQuery;
import org.springframework.data.elasticsearch.core.query.NativeSearchQueryBuilder;
import org.springframework.data.elasticsearch.core.query.Query;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.scheduling.annotation.Async;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Spring Data Elasticsearch repository for the {@link GiftCardDesign} entity.
 */
public interface GiftCardDesignSearchRepository
    extends ElasticsearchRepository<GiftCardDesign, Long>, GiftCardDesignSearchRepositoryInternal {}

interface GiftCardDesignSearchRepositoryInternal {
    Page<GiftCardDesign> search(String query, Pageable pageable);

    Page<GiftCardDesign> search(Query query);

    void index(GiftCardDesign entity);
}

class GiftCardDesignSearchRepositoryInternalImpl implements GiftCardDesignSearchRepositoryInternal {

    private final ElasticsearchRestTemplate elasticsearchTemplate;
    private final GiftCardDesignRepository repository;

    GiftCardDesignSearchRepositoryInternalImpl(ElasticsearchRestTemplate elasticsearchTemplate, GiftCardDesignRepository repository) {
        this.elasticsearchTemplate = elasticsearchTemplate;
        this.repository = repository;
    }

    @Override
    public Page<GiftCardDesign> search(String query, Pageable pageable) {
        NativeSearchQuery nativeSearchQuery = new NativeSearchQuery(queryStringQuery(query));
        return search(nativeSearchQuery.setPageable(pageable));
    }

    @Override
    public Page<GiftCardDesign> search(Query query) {
        SearchHits<GiftCardDesign> searchHits = elasticsearchTemplate.search(query, GiftCardDesign.class);
        List<GiftCardDesign> hits = searchHits.map(SearchHit::getContent).stream().collect(Collectors.toList());
        return new PageImpl<>(hits, query.getPageable(), searchHits.getTotalHits());
    }

    @Override
    public void index(GiftCardDesign entity) {
        repository.findById(entity.getId()).ifPresent(elasticsearchTemplate::save);
    }
}
