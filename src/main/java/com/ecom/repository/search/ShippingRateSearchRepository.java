package com.ecom.repository.search;

import static org.elasticsearch.index.query.QueryBuilders.queryStringQuery;

import com.ecom.domain.ShippingRate;
import com.ecom.repository.ShippingRateRepository;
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
 * Spring Data Elasticsearch repository for the {@link ShippingRate} entity.
 */
public interface ShippingRateSearchRepository extends ElasticsearchRepository<ShippingRate, Long>, ShippingRateSearchRepositoryInternal {}

interface ShippingRateSearchRepositoryInternal {
    Page<ShippingRate> search(String query, Pageable pageable);

    Page<ShippingRate> search(Query query);

    void index(ShippingRate entity);
}

class ShippingRateSearchRepositoryInternalImpl implements ShippingRateSearchRepositoryInternal {

    private final ElasticsearchRestTemplate elasticsearchTemplate;
    private final ShippingRateRepository repository;

    ShippingRateSearchRepositoryInternalImpl(ElasticsearchRestTemplate elasticsearchTemplate, ShippingRateRepository repository) {
        this.elasticsearchTemplate = elasticsearchTemplate;
        this.repository = repository;
    }

    @Override
    public Page<ShippingRate> search(String query, Pageable pageable) {
        NativeSearchQuery nativeSearchQuery = new NativeSearchQuery(queryStringQuery(query));
        return search(nativeSearchQuery.setPageable(pageable));
    }

    @Override
    public Page<ShippingRate> search(Query query) {
        SearchHits<ShippingRate> searchHits = elasticsearchTemplate.search(query, ShippingRate.class);
        List<ShippingRate> hits = searchHits.map(SearchHit::getContent).stream().collect(Collectors.toList());
        return new PageImpl<>(hits, query.getPageable(), searchHits.getTotalHits());
    }

    @Override
    public void index(ShippingRate entity) {
        repository.findById(entity.getId()).ifPresent(elasticsearchTemplate::save);
    }
}
