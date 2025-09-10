package com.ecom.repository.search;

import static org.elasticsearch.index.query.QueryBuilders.queryStringQuery;

import com.ecom.domain.OrderAdjustmentHistory;
import com.ecom.repository.OrderAdjustmentHistoryRepository;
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
 * Spring Data Elasticsearch repository for the {@link OrderAdjustmentHistory} entity.
 */
public interface OrderAdjustmentHistorySearchRepository
    extends ElasticsearchRepository<OrderAdjustmentHistory, Long>, OrderAdjustmentHistorySearchRepositoryInternal {}

interface OrderAdjustmentHistorySearchRepositoryInternal {
    Page<OrderAdjustmentHistory> search(String query, Pageable pageable);

    Page<OrderAdjustmentHistory> search(Query query);

    void index(OrderAdjustmentHistory entity);
}

class OrderAdjustmentHistorySearchRepositoryInternalImpl implements OrderAdjustmentHistorySearchRepositoryInternal {

    private final ElasticsearchRestTemplate elasticsearchTemplate;
    private final OrderAdjustmentHistoryRepository repository;

    OrderAdjustmentHistorySearchRepositoryInternalImpl(
        ElasticsearchRestTemplate elasticsearchTemplate,
        OrderAdjustmentHistoryRepository repository
    ) {
        this.elasticsearchTemplate = elasticsearchTemplate;
        this.repository = repository;
    }

    @Override
    public Page<OrderAdjustmentHistory> search(String query, Pageable pageable) {
        NativeSearchQuery nativeSearchQuery = new NativeSearchQuery(queryStringQuery(query));
        return search(nativeSearchQuery.setPageable(pageable));
    }

    @Override
    public Page<OrderAdjustmentHistory> search(Query query) {
        SearchHits<OrderAdjustmentHistory> searchHits = elasticsearchTemplate.search(query, OrderAdjustmentHistory.class);
        List<OrderAdjustmentHistory> hits = searchHits.map(SearchHit::getContent).stream().collect(Collectors.toList());
        return new PageImpl<>(hits, query.getPageable(), searchHits.getTotalHits());
    }

    @Override
    public void index(OrderAdjustmentHistory entity) {
        repository.findById(entity.getId()).ifPresent(elasticsearchTemplate::save);
    }
}
