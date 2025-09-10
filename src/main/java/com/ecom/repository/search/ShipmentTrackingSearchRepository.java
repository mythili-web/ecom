package com.ecom.repository.search;

import static org.elasticsearch.index.query.QueryBuilders.queryStringQuery;

import com.ecom.domain.ShipmentTracking;
import com.ecom.repository.ShipmentTrackingRepository;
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
 * Spring Data Elasticsearch repository for the {@link ShipmentTracking} entity.
 */
public interface ShipmentTrackingSearchRepository
    extends ElasticsearchRepository<ShipmentTracking, Long>, ShipmentTrackingSearchRepositoryInternal {}

interface ShipmentTrackingSearchRepositoryInternal {
    Page<ShipmentTracking> search(String query, Pageable pageable);

    Page<ShipmentTracking> search(Query query);

    void index(ShipmentTracking entity);
}

class ShipmentTrackingSearchRepositoryInternalImpl implements ShipmentTrackingSearchRepositoryInternal {

    private final ElasticsearchRestTemplate elasticsearchTemplate;
    private final ShipmentTrackingRepository repository;

    ShipmentTrackingSearchRepositoryInternalImpl(ElasticsearchRestTemplate elasticsearchTemplate, ShipmentTrackingRepository repository) {
        this.elasticsearchTemplate = elasticsearchTemplate;
        this.repository = repository;
    }

    @Override
    public Page<ShipmentTracking> search(String query, Pageable pageable) {
        NativeSearchQuery nativeSearchQuery = new NativeSearchQuery(queryStringQuery(query));
        return search(nativeSearchQuery.setPageable(pageable));
    }

    @Override
    public Page<ShipmentTracking> search(Query query) {
        SearchHits<ShipmentTracking> searchHits = elasticsearchTemplate.search(query, ShipmentTracking.class);
        List<ShipmentTracking> hits = searchHits.map(SearchHit::getContent).stream().collect(Collectors.toList());
        return new PageImpl<>(hits, query.getPageable(), searchHits.getTotalHits());
    }

    @Override
    public void index(ShipmentTracking entity) {
        repository.findById(entity.getId()).ifPresent(elasticsearchTemplate::save);
    }
}
